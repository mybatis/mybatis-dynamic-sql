# Where Conditions

MyBatis Dynamic SQL supports a wide variety of where clause conditions. All conditions can be combined with "and" and
"or" operators to create arbitrarily complex where clauses.

In the following examples:

  * "x" and "y" are values that will be rendered as prepared statement parameters. The resulting SQL is rendered in a
    format that is compatible with the target runtime (either MyBatis or Spring), but we will show standard prepared
    statement parameter markers for simplicity.
  * "foo" and "bar" are instances of SqlColumn.

## Simple Conditions

Simple conditions are the most common - they render the basic SQL operators.

| Condition                   | Example                                  | Result                                                                                                                                                                                    |
|-----------------------------|------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Between                     | where(foo, isBetween(x).and(y))          | `where foo between ? and ?`                                                                                                                                                               |
| Equals                      | where(foo, isEqualTo(x))                 | `where foo = ?`                                                                                                                                                                           |
| Greater Than                | where(foo, isGreaterThan(x))             | `where foo > ?`                                                                                                                                                                           |
| Greater Than or Equals      | where(foo, isGreaterThanOrEqualTo(x))    | `where foo >= ?`                                                                                                                                                                          |
| In                          | where(foo, isIn(x, y))                   | `where foo in (?,?)`                                                                                                                                                                      |
| In (case insensitive)       | where(foo, isInCaseInsensitive(x, y))    | `where upper(foo) in (?,?)` (the framework will transform the values for x and y to upper case)                                                                                           |
| Less Than                   | where(foo, isLessThan(x))                | `where foo < ?`                                                                                                                                                                           |
| Less Than or Equals         | where(foo, isLessThanOrEqualTo(x))       | `where foo <= ?`                                                                                                                                                                          |
| Like                        | where(foo, isLike(x))                    | `where foo like ?` (the framework DOES NOT add the SQL wild cards to the value - you will need to do that yourself)                                                                       |
| Like (case insensitive)     | where(foo, isLikeCaseInsensitive(x))     | `where upper(foo) like ?` (the framework DOES NOT add the SQL wild cards to the value - you will need to do that yourself, the framework will transform the value of x to upper case)     |
| Not Between                 | where(foo, isNotBetween(x).and(y))       | `where foo not between ? and ?`                                                                                                                                                           |
| Not Equals                  | where(foo, isNotEqualTo(x))              | `where foo <> ?`                                                                                                                                                                          |
| Not In                      | where(foo, isNotIn(x, y))                | `where foo not in (?,?)`                                                                                                                                                                  |
| Not In (case insensitive)   | where(foo, isNotInCaseInsensitive(x, y)) | `where upper(foo) not in (?,?)` (the framework will transform the values for x and y to upper case)                                                                                       |
| Not Like                    | where(foo, isNotLike(x))                 | `where foo not like ?` (the framework DOES NOT add the SQL wild cards to the value - you will need to do that yourself)                                                                   |
| Not Like (case insensitive) | where(foo, isNotLikeCaseInsensitive(x))  | `where upper(foo) not like ?` (the framework DOES NOT add the SQL wild cards to the value - you will need to do that yourself, the framework will transform the value of x to upper case) |
| Not Null                    | where(foo, isNotNull())                  | `where foo is not null`                                                                                                                                                                   |
| Null                        | where(foo, isNull())                     | `where foo is null`                                                                                                                                                                       |


### Case-Insensitive Conditions

The database applies `upper` to the column in both examples below. Choose a condition based on where you
want to uppercase the parameter:

| Condition | Rendered SQL | Bound value |
| --- | --- | --- |
| `where(code, isLikeCaseInsensitive("item"))` | `where upper(code) like ?` | Java's `"item".toUpperCase()` |
| `where(code, isLikeWithDatabaseUpper("item"))` | `where upper(code) like upper(?)` | `item` |

The JVM and the database can use different casing rules. For example, Java with a Turkish locale converts
`item` to `İTEM`, while a database may convert it to `ITEM`. In this case, even an identical value may not match.
Use `isLikeWithDatabaseUpper`, `isNotLikeWithDatabaseUpper`, `isInWithDatabaseUpper` or `isNotInWithDatabaseUpper`
to apply the database's rules to both sides. For `IN` and `NOT IN`, each parameter has its own `upper(?)`.

These conditions also have `WhenPresent` variants. Their `filter` and `map` callbacks receive the original case.
Only String parameters are wrapped in `upper`.

## Subqueries

Many conditions can be rendered with subqueries.

| Condition               | Example                                                                              | Result                                                    |
|-------------------------|--------------------------------------------------------------------------------------|-----------------------------------------------------------|
| Equals                  | where(foo, isEqualTo(select(bar).from(table2).where(bar, isEqualTo(x)))              | `where foo = (select bar from table2 where bar = ?)`      |
| Greater Than            | where(foo, isGreaterThan(select(bar).from(table2).where(bar, isEqualTo(x)))          | `where foo > (select bar from table2 where bar = ?)`      |
| Greater Than  or Equals | where(foo, isGreaterThanOrEqualTo(select(bar).from(table2).where(bar, isEqualTo(x))) | `where foo >= (select bar from table2 where bar = ?)`     |
| In                      | where(foo, isIn(select(bar).from(table2).where(bar, isLessThan(x)))                  | `where foo in (select bar from table2 where bar < ?)`     |
| Less Than               | where(foo, isLessThan(select(bar).from(table2).where(bar, isEqualTo(x)))             | `where foo < (select bar from table2 where bar = ?)`      |
| Less Than  or Equals    | where(foo, isLessThanOrEqualTo(select(bar).from(table2).where(bar, isEqualTo(x)))    | `where foo <= (select bar from table2 where bar = ?)`     |
| Not Equals              | where(foo, isNotEqualTo(select(bar).from(table2).where(bar, isEqualTo(x)))           | `where foo <> (select bar from table2 where bar = ?)`     |
| Not In                  | where(foo, isNotIn(select(bar).from(table2).where(bar, isLessThan(x)))               | `where foo not in (select bar from table2 where bar < ?)` |


## Column Comparison Conditions

Column comparison conditions can be used to write where clauses comparing the values of columns in a table.

| Condition              | Example                                 | Result             |
|------------------------|-----------------------------------------|--------------------|
| Equals                 | where(foo, isEqualTo(bar))              | `where foo = bar`  |
| Greater Than           | where(foo, isGreaterThan(bar))          | `where foo > bar`  |
| Greater Than or Equals | where(foo, isGreaterThanOrEqualTo(bar)) | `where foo >= bar` |
| Less Than              | where(foo, isLessThan(bar))             | `where foo < bar`  |
| Less Than or Equals    | where(foo, isLessThanOrEqualTo(bar))    | `where foo <= bar` |
| Not Equals             | where(foo, isNotEqualTo(bar))           | `where foo <> bar` |

## Value Transformation

All conditions (except `isNull` and `isNotNull`) support a `map` function that allows you to transform the value(s)
associated with the condition before the statement is rendered. The map function functions similarly to the JDK
standard `map` functions on Streams and Optionals - it allows you to transform a value and change the data type.

For example, suppose you want to code a wild card search with the SQL `like` operator. To make this work, you will
need to append SQL wildcards to the search value. This can be accomplished directly in the condition with a `map`
method as follows:

```java
List<Animal> search(String searchName) {
        SelectStatementProvider selectStatement=select(id,animalName,bodyWeight,brainWeight)
        .from(animalData)
        .where(animalName,isLike(searchName).map(s -> "%"+s+"%"))
        .orderBy(id)
        .build()
        .render(RenderingStrategies.MYBATIS3);

        ...
}
```

You can see the `map` method accepts a lambda that adds SQL wildcards to the `searchName` field. This is more succinct
if you use a method reference:

```java
List<Animal> search(String searchName){
        SelectStatementProvider selectStatement=select(id,animalName,bodyWeight,brainWeight)
        .from(animalData)
        .where(animalName,isLike(searchName).map(this::appendWildCards))
        .orderBy(id)
        .build()
        .render(RenderingStrategies.MYBATIS3);
}

String appendWildCards(String in) {
    return "%" + in + "%";
}
```

The `map` on each condition accepts a lambda expression that can be used to transform the value(s) associated with the
condition. The lambda is the standard JDK type `Function&lt;T,R&gt;` where `T` is the type of the condition and `R`
is the output type. For most conditions this should be fairly simple to understand. The unusual cases are detailed
below:

1. The `Between` and `NotBetween` conditions have `map` methods that accept one or two map functions. If you pass
   one function, it will be applied to both values in the condition. If you supply two functions, then they will be
   applied to the first and second values respectively.
2. The `In` and `NotIn` conditions accept a single mapping function, and it will be applied to all values in the
   collection of values in the condition.

## Optional Conditions

All conditions support optionality - meaning they can be configured to render into the final SQL if a configured test
passes. Optionality is implemented via standard "filter" and "map" methods - which behave very similarly to the "filter"
and "map" methods in `java.util.Optional`. In general, if a condition's "filter" method is not satisfied, then the
condition will not be rendered. The "map" method can be used the alter the value in a condition before the condition
is rendered.

For example, you could code a search like this:

```java
    public List<AnimalData> searchPeople(String animalName_, Double bodyWeight_, Double brainWeight_) {
        ...
        SelectStatementProvider selectStatement = select(id, animalName, bodyWeight, brainWeight)
                .from(animalData)
                .where(animalName, isEqualTo(animalName_).filter(Objects::nonNull))
                .and(bodyWeight, isEqualTo(bodyWeight_).filter(Objects::nonNull))
                .and(brainWeight, isEqualTo(brainWeight_).filter(Objects::nonNull))
                .build()
                .render(RenderingStrategies.MYBATIS3);
        ...
    }
```

In this example, the three conditions will only be rendered if the values passed to them are not null.
If all three values are null, then no where clause would be generated. In the default configuration, this will
cause a `NonRenderingWhereClauseException` to be thrown.

Each of the conditions accepts a lambda expression that can be used to determine if the condition should render or not.
The lambdas will all be of standard JDK types (either `java.util.function.BooleanSupplier`,
`java.util.function.Predicate`, or `java.util.function.BiPredicate` depending on the type of condition). The following
table lists the optional conditions and shows how to use them:

| Condition                 | Example                                                                | Rendering Rules                                                                                                                                    |
|---------------------------|------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------|
| Between                   | where(foo, isBetween(x).and(y).filter(BiPredicate))                    | The library will pass x and y to the BiPredicate's test method. The condition will render if BiPredicate.test(x, y) returns true                   |
| Between                   | where(foo, isBetween(x).and(y).filter(Predicate))                      | The library will invoke the Predicate's test method twice - once with x, once with y. The condition will render if both function calls return true |
| Equals                    | where(foo, isEqualTo(x).filter(Predicate))                             | The library will pass x to the Predicate's test method. The condition will render if Predicate.test(x) returns true                                |
| Greater Than              | where(id, isGreaterThan(x).filter(Predicate))                          | The library will pass x to the Predicate's test method. The condition will render if Predicate.test(x) returns true                                |
| Greater Than or Equals    | where(id, isGreaterThanOrEqualTo(x).filter(Predicate))                 | The library will pass x to the Predicate's test method. The condition will render if Predicate.test(x) returns true                                |
| Less Than                 | where(id, isLessThan(x).filter(Predicate))                             | The library will pass x to the Predicate's test method. The condition will render if Predicate.test(x) returns true                                |
| Less Than or Equals       | where(id, isLessThanOrEqualTo(x).filter(Predicate))                    | The library will pass x to the Predicate's test method. The condition will render if Predicate.test(x) returns true                                |
| Like                      | where(id, isLike(x).filter(Predicate))                                 | The library will pass x to the Predicate's test method. The condition will render if Predicate.test(x) returns true                                |
| Like Case Insensitive     | where(id, isLikeCaseInsensitive(x).filter(Predicate&lt;String&gt;))    | The library will pass x to the Predicate's test method. The condition will render if Predicate.test(x) returns true                                |
| Not Between               | where(id, isNotBetween(x).and(y).filter(BiPredicate))                  | The library will pass x and y to the BiPredicate's test method. The condition will render if BiPredicate.test(x, y) returns true                   |
| Not Between               | where(foo, isNotBetween(x).and(y).filter(Predicate))                   | The library will invoke the Predicate's test method twice - once with x, once with y. The condition will render if both function calls return true |
| Not Equals                | where(id, isNotEqualTo(x).filter(Predicate))                           | The library will pass x to the Predicate's test method. The condition will render if Predicate.test(x) returns true                                |
| Not Like                  | where(id, isNotLike(x).filter(Predicate))                              | The library will pass x to the Predicate's test method. The condition will render if Predicate.test(x) returns true                                |
| Not Like Case Insensitive | where(id, isNotLikeCaseInsensitive(x).filter(Predicate&lt;String&gt;)) | The library will pass x to the Predicate's test method. The condition will render if Predicate.test(x) returns true                                |
| Not Null                  | where(id, isNotNull().filter(BooleanSupplier)                          | The condition will render if BooleanSupplier.getAsBoolean() returns true                                                                           |
| Null                      | where(id, isNull().filter(BooleanSupplier)                             | The condition will render if BooleanSupplier.getAsBoolean() returns true                                                                           |

### "When Present" Condition Builders
The library supplies conditions for use in the common case of checking for null
values. The table below lists the rendering rules for each of these "when present" conditions.

| Condition                 | Example                                           | Rendering Rules                                               |
|---------------------------|---------------------------------------------------|---------------------------------------------------------------|
| Between                   | where(foo, isBetweenWhenPresent(x).and(y))        | The condition will render if both x and y values are non-null |
| Equals                    | where(foo, isEqualToWhenPresent(x))               | The condition will render if x is non-null                    |
| Greater Than              | where(id, isGreaterThanWhenPresent(x))            | The condition will render if x is non-null                    |
| Greater Than or Equals    | where(id, isGreaterThanOrEqualToWhenPresent(x))   | The condition will render if x is non-null                    |
| Less Than                 | where(id, isLessThanWhenPresent(x))               | The condition will render if x is non-null                    |
| Less Than orEquals        | where(id, isLessThanOrEqualToWhenPresent(x))      | The condition will render if x is non-null                    |
| Like                      | where(id, isLikeWhenPresent(x))                   | The condition will render if x is non-null                    |
| Like Case Insensitive     | where(id, isLikeCaseInsensitiveWhenPresent(x))    | The condition will render if x is non-null                    |
| Not Between               | where(id, isNotBetweenWhenPresent(x).and(y))      | The condition will render if both x and y values are non-null |
| Not Equals                | where(id, isNotEqualToWhenPresent(x))             | The condition will render if x is non-null                    |
| Not Like                  | where(id, isNotLikeWhenPresent(x))                | The condition will render if x is non-null                    |
| Not Like Case Insensitive | where(id, isNotLikeCaseInsensitiveWhenPresent(x)) | The condition will render if x is non-null                    |

With our adoption of JSpecify, it is now considered a misuse of the library to pass a null value into a condition
unless the condition is one of the "when present" conditions. If you previously wrote code like this:

```java
... where (id, isEqualTo(x).filter(Objects::nonNull)) ...
```

Starting in version 2.0.0 of the library, you will now see IDE warnings related to nullability. You should change it
to this:

```java
... where (id, isEqualToWhenPresent(x)) ...
```

### Optionality with the "In" Conditions
Optionality with the "in" and "not in" conditions is a bit more complex than the other types of conditions. The rules
are different for the base conditions ("isIn", "isNotIn", etc.) and the "when present" conditions ("isInWhenPresent",
"isNotInWhenPresent", etc.).

Optionality of the "in" conditions is more about the optionality
of the *values* of the condition. The library comes with functions that will filter out null values, and will upper
case String values to enable case-insensitive queries. There are extension points to add additional filtering and
mapping if you so desire.

Starting with version 1.5.2, we made a change to the rendering rules for the "in" conditions. This was done to limit the
danger of conditions failing to render and thus affecting more rows than expected. For the base conditions ("isIn",
"isNotIn", etc.), if the list of values is empty, then the library will throw
`org.mybatis.dynamic.sql.exception.InvalidSqlException`. We believe this is the safest outcome. For example, suppose
a DELETE statement was coded as follows:

```java
   delete.from(foo)
     .where(status, isTrue())
     .and(id, isIn(Collections.emptyList()));
```

This will cause a runtime error due to invalid SQL, but it eliminates the possibility of deleting ALL rows with
active status. If you want to allow the "in" condition to drop from the SQL if the list is empty, then use the
"inWhenPresent" condition.

The following table shows the effect of different inputs on "in" and "inWhenPresent". The same rules apply to "notIn"
and the case-insensitive versions of these conditions:

| Input                                    | Effect                                                                            |
|------------------------------------------|-----------------------------------------------------------------------------------|
| isIn(null)                               | NullPointerException thrown                                                       |
| isIn(Collections.emptyList())            | InvalidSqlException thrown                                                        |
| isIn(2, 3, null)                         | Rendered as "in (?, ?, ?)" (Parameter values are 2, 3, and null)                  |
| isInWhenPresent(null)                    | Condition Not Rendered                                                            |
| isInWhenPresent(Collections.emptyList()) | Condition Not Rendered                                                            |
| isInWhenPresent(2, 3, null)              | Rendered as "in (?, ?)" (Parameter values are 2 and 3. The null value is dropped) |


The following table shows the different "in" conditions and how they will render for different sets of inputs.
The table assumes the following types of input:

- Example 1 assumes an input list of ("foo", null, "bar") - like `where(name, isIn("foo", null, "bar"))`
- Example 2 assumes an input list of (null) - like `where(name, isIn((String)null))`


| Condition                         | Nulls Filtered | Strings Mapped to Uppercase | Example 1 Rendering                     | Example 2 Rendering       |
|-----------------------------------|----------------|-----------------------------|-----------------------------------------|---------------------------|
| IsIn                              | No             | No                          | name in ('foo', null, 'bar')            | name in (null)            |
| IsInWhenPresent                   | Yes            | No                          | name in ('foo', 'bar')                  | Not Rendered              |
| IsInCaseInsensitive               | No             | Yes                         | upper(name) in ('FOO', null, 'BAR')     | upper(name) in (null)     |
| IsInCaseInsensitiveWhenPresent    | Yes            | Yes                         | upper(name) in ('FOO', 'BAR')           | Not Rendered              |
| IsNotIn                           | No             | No                          | name not in ('foo', null, 'bar')        | name not in (null)        |
| IsNotInWhenPresent                | Yes            | No                          | name not in ('foo', 'bar')              | Not Rendered              |
| IsNotInCaseInsensitive            | No             | Yes                         | upper(name) not in ('FOO', null, 'BAR') | upper(name) not in (null) |
| IsNotInCaseInsensitiveWhenPresent | Yes            | Yes                         | upper(name) not in ('FOO', 'BAR')       | Not Rendered              |

If none of these options meet your needs, the "In" conditions also support "map" and "filter" methods for the values.
This gives you great flexibility to alter or filter the value list before the condition is rendered.

For example, suppose you wanted to code an "in" condition that accepted a list of strings, but you want to filter out
any null or blank string, and you want to trim all strings. This can be accomplished with code like this:

```java
    SelectStatementProvider selectStatement = select(id, animalName, bodyWeight, brainWeight)
            .from(animalData)
            .where(animalName, isIn("  Mouse", "  ", null, "", "Musk shrew  ")
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .filter(not(String::isEmpty)))
            .orderBy(id)
            .build()
            .render(RenderingStrategies.MYBATIS3);
```

This code is a bit cumbersome, so if this is a common use case you could build a specialization of the `IsIn` condition
as follows:

```java
import org.mybatis.dynamic.sql.SqlBuilder;

public class MyInCondition {
    public static IsIn<String> isIn(String... values) {
        return SqlBuilder.isIn(values)
               .filter(Objects::nonNull)
               .map(String::trim)
               .filter(not(String::isEmpty));
    }
}
```

Then the condition could be used in a query as follows:

```java
    SelectStatementProvider selectStatement = select(id, animalName, bodyWeight, brainWeight)
            .from(animalData)
            .where(animalName, MyInCondition.isIn("  Mouse", "  ", null, "", "Musk shrew  "))
            .orderBy(id)
            .build()
            .render(RenderingStrategies.MYBATIS3);
```

## Potential for Non Rendering Where Clauses

An "inWhenPresent" condition will be dropped from rendering if the list of values is empty. Other conditions could be
dropped from a where clause due to filtering. If all conditions fail to render, then the entire where clause will be
dropped from the rendered SQL. In general, we think it is a good thing that the library will not render invalid SQL.
But this stance does present a danger - if a where clause is dropped from the rendered SQL, then the statement could
end up impacting all rows in a table. For example, a delete statement could inadvertently delete all rows in a table.

By default, and out of an abundance of caution, the library will not allow a statement to render if the entire where
clause will be dropped. If a where clause is coded, but fails to render, then the library will throw a
`NonRenderingWhereClauseException` by default.

If no where clause is coded in a statement, then we assume the statement is intended to affect all rows in a table.
In that case no exception will be thrown.

This behavior can be modified through configuration - either globally for the entire library, or for each statement
individually. See the "Configuration of the Library" page for details on configuration options.
