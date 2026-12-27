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
package org.mybatis.dynamic.sql.render;

import java.util.Optional;

import org.mybatis.dynamic.sql.SqlTable;

public interface TableAliasCalculator {

    /**
     * Calculates the alias for a column.
     *
     * <p>If the table has an alias, that alias is returned. In the case of joins, it is always required to have an
     * alias. So separating the methods allows us to build a calculator that will always return an alias for a column,
     * but not necessarily return the alias for a table.
     *
     * @param table the table
     * @return the alias, if any
     */
    Optional<String> aliasForColumn(SqlTable table);

    Optional<String> aliasForTable(SqlTable table);

    static TableAliasCalculator empty() {
        return new TableAliasCalculator() {
            @Override
            public Optional<String> aliasForColumn(SqlTable table) {
                return table.tableAlias();
            }

            @Override
            public Optional<String> aliasForTable(SqlTable table) {
                return table.tableAlias();
            }
        };
    }
}
