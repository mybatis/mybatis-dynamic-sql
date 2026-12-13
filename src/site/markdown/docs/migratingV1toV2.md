# V1 to V2 Migration Guide

Version 2 of MyBatis Dynamic SQL introduced many new features. On this page we will provide examples for the more
significant changes - changes that are more substantial than following deprecation messages.

## Java DSL Completers

Version 2.0 introduces Java completer interfaces in `org.mybatis.dynamic.sql.dsl`. Some `MyBatis3Utils` methods accept
both the original and the new interfaces. If you pass an inline lambda directly to one of these methods, the compiler
can find both overloads applicable. Import the new completer type and assign the lambda to a variable of that type
so the compiler selects the intended overload.

The following code uses the mapper and table objects from [MyBatis3 Support](mybatis3.html).

```java
import org.mybatis.dynamic.sql.dsl.SelectDSLCompleter;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

SelectDSLCompleter byId = c -> c.where(id, isEqualTo(42));
List<PersonRecord> rows = MyBatis3Utils.selectList(mapper::selectMany, selectList, person, byId);
```

Use the corresponding `CountDSLCompleter`, `UpdateDSLCompleter`, or `DeleteDSLCompleter` for count, update, or delete
calls. A mapper method with a completer parameter already gives an inline lambda a target type. For an unfiltered
select, the new `SelectDSLCompleter.allRows()` returns the completer directly.

## Kotlin Join Syntax

The Java DSL for joins was changed to allow much more flexible joins. Of course, not all capabilities are supported in
all databases, but you should now be able to code most joins specification that are supported by your database.
The changes in the Java DSL are mostly internal and should not impact most users. The `equalTo` methods has been
deprecated in favor of `isEqualTo`, but all other changes should be hidden.

Like the Java DSL, the V2 Kotlin DSL offers a fully flexible join specification and allows for much more flexible join
specifications. The changes in the Kotlin DSL allow a more natural expressions of a join specification. The main
difference is that the "on" keyword should be moved outside the join specification lambda (it is now an infix function).
Inside the lambda, the conditions should be rewritten to match the syntax of a where clause.

V1 (Deprecated) Join Specification Example:
```kotlin
val selectStatement = select(
    orderMaster.orderId, orderMaster.orderDate,
    orderDetail.lineNumber, orderDetail.description, orderDetail.quantity
) {
    from(orderMaster, "om")
    join(orderDetail, "od") {
        on(orderMaster.orderId) equalTo orderDetail.orderId
        and(orderMaster.orderId) equalTo constant("1")
    }
}
```

V2 Join Specification Example:
```kotlin
val selectStatement = select(
    orderMaster.orderId, orderMaster.orderDate,
    orderDetail.lineNumber, orderDetail.description, orderDetail.quantity
) {
    from(orderMaster, "om")
    join(orderDetail, "od") on {
        orderMaster.orderId isEqualTo orderDetail.orderId
        and { orderMaster.orderId isEqualTo constant("1") }
    }
}
```

Notice that the "on" keyword has been moved outside the lambda, and the conditions are coded with the same syntax used
by WHERE, HAVING, and CASE expressions.

The prior syntax is deprecated and will be removed in a future release.
