/*
 *    Copyright 2016-2026 the original author or authors.
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */
package org.mybatis.dynamic.sql.configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mybatis.dynamic.sql.SqlBuilder.*;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import org.mybatis.dynamic.sql.SqlColumn;
import org.mybatis.dynamic.sql.SqlTable;
import org.mybatis.dynamic.sql.render.RenderingStrategies;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

@Isolated
class DatabaseUpperCaseTest {
    private static boolean previousSetting;
    private final SqlTable products = SqlTable.of("products");
    private final SqlColumn<String> code = products.column("code");

    @BeforeAll
    static void enableDatabaseUpperCase() {
        previousSetting = GlobalContext.getConfiguration().isDatabaseUpperCaseEnabled();
        setDatabaseUpperCase(true);
    }

    @AfterAll
    static void restoreConfiguration() {
        setDatabaseUpperCase(previousSetting);
    }

    private static void setDatabaseUpperCase(boolean enabled) {
        byte[] properties = ("useDatabaseUpperCase=" + enabled).getBytes(StandardCharsets.ISO_8859_1);
        GlobalContext.getConfiguration().loadProperties(new ByteArrayInputStream(properties), "test");
    }

    @Test
    void identicalValuesMatchEvenWhenTheJvmUsesTurkishCasing() {
        Locale original = Locale.getDefault();
        Locale display = Locale.getDefault(Locale.Category.DISPLAY);
        Locale format = Locale.getDefault(Locale.Category.FORMAT);
        try (var ds = new SingleConnectionDataSource("jdbc:hsqldb:mem:gh1201;shutdown=true", "sa", "", true)) {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            var jdbc = new NamedParameterJdbcTemplate(ds);
            jdbc.getJdbcTemplate().execute("create table products (code varchar(20))");
            jdbc.getJdbcTemplate().execute("insert into products values ('item')");

            var query = select(code).from(products)
                    .where(code, isLikeCaseInsensitive("item"))
                    .build().render(RenderingStrategies.SPRING_NAMED_PARAMETER);

            assertThat(jdbc.queryForList(query.getSelectStatement(), query.getParameters(), String.class))
                    .containsExactly("item");
            assertThat(query.getParameters()).containsEntry("p1", "item");
        } finally {
            Locale.setDefault(original);
            Locale.setDefault(Locale.Category.DISPLAY, display);
            Locale.setDefault(Locale.Category.FORMAT, format);
        }
    }

    @Test
    void wrapOnlyCaseInsensitivePlaceholdersAfterFilteringAndMapping() {
        var query = select(code).from(products)
                .where(code, isInCaseInsensitiveWhenPresent("item", null, "other"))
                .and(code, isNotLikeCaseInsensitive("skip").filter("skip"::equals).map(s -> s + "%"))
                .and(code, isEqualTo("item"))
                .build().render(RenderingStrategies.MYBATIS3);

        assertThat(query.getSelectStatement()).isEqualTo("select code from products"
                + " where upper(code) in (upper(#{parameters.p1}),upper(#{parameters.p2}))"
                + " and upper(code) not like upper(#{parameters.p3}) and code = #{parameters.p4}");
        assertThat(query.getParameters()).containsEntry("p1", "item").containsEntry("p2", "other")
                .containsEntry("p3", "skip%").containsEntry("p4", "item");
    }

    @Test
    void leaveNonStringParametersAlone() {
        SqlColumn<Integer> id = products.column("id");
        var query = select(id).from(products)
                .where(id, isInCaseInsensitive("42").map(Integer::valueOf))
                .build().render(RenderingStrategies.SPRING_NAMED_PARAMETER);

        assertThat(query.getSelectStatement()).isEqualTo("select id from products where upper(id) in (:p1)");
        assertThat(query.getParameters()).containsEntry("p1", 42);
    }
}
