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
package org.mybatis.dynamic.sql.select;

import java.sql.JDBCType;

import org.junit.jupiter.api.Test;
import org.mybatis.dynamic.sql.SqlColumn;
import org.mybatis.dynamic.sql.SqlTable;
import org.mybatis.dynamic.sql.render.RenderingStrategies;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;
import static org.mybatis.dynamic.sql.SqlBuilder.select;
import static org.mybatis.dynamic.sql.SqlBuilder.selectDistinct;

class SelectHintTest {
    private final SqlTable table = SqlTable.of("foo");
    private final SqlColumn<Integer> id = table.column("id", JDBCType.INTEGER);

    @Test
    void rendersHintBeforeDistinctAndPreservesParameters() {
        var statement = selectDistinct(id).withHint("  PARALLEL(4)  ")
                .from(table).where(id, isEqualTo(3))
                .build().render(RenderingStrategies.MYBATIS3);

        assertThat(statement.getSelectStatement())
                .isEqualTo("select /*+ PARALLEL(4) */ distinct id from foo where id = #{parameters.p1,jdbcType=INTEGER}");
        assertThat(statement.getParameters()).containsEntry("p1", 3);
    }

    @Test
    void hintsBelongToIndividualUnionExpressions() {
        var statement = select(id).withHint("INDEX(foo idx)").from(table)
                .unionAll().select(id).from(table)
                .union().selectDistinct(id).withHint("PARALLEL(2)").from(table)
                .build().render(RenderingStrategies.MYBATIS3);

        assertThat(statement.getSelectStatement()).isEqualTo(
                "select /*+ INDEX(foo idx) */ id from foo union all select id from foo "
                        + "union select /*+ PARALLEL(2) */ distinct id from foo");
    }

    @Test
    void rejectsInvalidHints() {
        assertThatNullPointerException().isThrownBy(() -> select(id).withHint(null));
        for (String hint : new String[]{"", "  ", "INDEX */ select", "/*+ INDEX */"}) {
            assertThatIllegalArgumentException().isThrownBy(() -> select(id).withHint(hint));
        }
    }
}
