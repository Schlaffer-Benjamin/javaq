# Ideas for JavaQ

These suggestions are based on the current source and README. They aim to build on
JavaQ's lightweight, zero-runtime-dependency, fluent-query approach.

## Highest-impact additions

1. **Add aggregate operators to `Query`** — Provide `sum`, `average`, `min`,
   `max`, and selector-based overloads, plus a general `aggregate` operation.
   These are natural terminal operations for a LINQ-style library.
   Example: `JQ.from(orders).sum(Order::total)`.

2. **Add `groupBy`** — Group items by a key, returning groups that preserve
   encounter order. Consider a small `Grouping<K, V>` type that is itself
   iterable, with an optional overload to project each group.
   Example: `people.groupBy(Person::department)`.

3. **Add in-memory joins** — Implement `join` and `leftJoin` for `Query`,
   matching values by key selectors. These make the collection API useful for
   combining related data without dropping down to loops.
   Example: `orders.join(customers, Order::customerId, Customer::id, ...)`.

4. **Make the SQL roadmap features available and documented** — `ROADMAP.md`
   marks JOIN, GROUP BY/aggregations, and `SQL.transaction(...)` as shipped,
   but the current `SqlBuilder` API has no join/grouping methods and `SQL` has
   no transaction helper. Complete these features or revise the roadmap so it
   accurately describes the release. A transaction helper should commit on
   success, roll back on failure, and preserve the original exception.

5. **Guard unfiltered updates** — Deletes currently require a `where` clause,
   but updates do not. Rejecting an update with no filter by default would
   prevent an easy-to-miss full-table change; an explicit opt-in could support
   intentional bulk updates.

6. **Add a custom SQL row-mapping hook** — Allow callers to map a `ResultSet`
   row through a supplied mapper, alongside the built-in record and
   no-argument-class mapping. This covers nested objects, custom naming, and
   database-specific types without expanding reflection rules.
   Example: `query.toList(connection, rs -> new User(rs.getLong("id"), ...))`.

7. **Support streaming SQL results** — Add an `AutoCloseable` result/cursor API
   (or a callback-based row visitor) so large results do not have to be
   materialized as a `List`. Document connection and statement ownership
   clearly, and ensure resources close on early termination.

## Query and data-format improvements

8. **Add indexed and paired query operators** — Offer `selectIndexed` (or an
   indexed `forEach`) and `zip` to make index-aware transformations and
   pairwise combinations concise. Keep them lazy where possible.

9. **Add `chunk` and sliding-window operations** — `chunk(size)` can process
   large or batched inputs in bounded groups; a separate `window(size)` can
   expose overlapping windows for analytics. Validate sizes and document
   whether each final group may be shorter.

10. **Offer a real JSON serializer** — `JsonNode.toString()` currently returns
    the wrapped Java value's string form, which is not necessarily valid JSON.
    Add an explicit `toJson()` (or make `toString()` serialize JSON) that
    correctly escapes strings and serializes arrays, objects, numbers,
    booleans, and null.

11. **Add JSON-to-record mapping** — Provide a mapping API for JSON objects to
    records and ordinary classes, similar to CSV and SQL mapping. Define
    behavior for missing fields, explicit `null`, type mismatches, and nested
    objects before exposing it.
    Example: `JSON.of(text).items().as(User.class)`.

12. **Expand JSON path navigation** — Extend `path` beyond dot-separated object
    keys to support array indices, such as `orders.0.id`, and consider a
    separate wildcard/selection API for arrays. Keep the current simple path
    behavior compatible.

13. **Add CSV schema and conversion options** — Support configurable trimming,
    empty-value/null handling, date/time formats, and strict versus lenient
    row validation. Report row and column context when parsing or conversion
    fails; this makes imports easier to diagnose.

14. **Write CSV from a `Query` or `Writer`** — Add a streaming export path that
    accepts an iterable query and writes rows incrementally, rather than
    requiring callers to prepare a list. Include resource ownership and
    charset behavior in the API contract.

## HTTP and usability improvements

15. **Complete HTTP method and body support** — Add `put`, `patch`, and
    optionally `head` entry points, plus helpers such as `jsonBody(...)` that
    set the appropriate content type. Consider a response API that exposes
    status, headers, and body together instead of requiring `sendRaw()` to
    inspect non-2xx responses.

16. **Add asynchronous HTTP execution** — Provide a `fetchAsync()` backed by
    `HttpClient.sendAsync`, returning a `CompletionStage` and preserving the
    existing error behavior for unsuccessful statuses. This allows the wrapper
    to compose with asynchronous Java applications without blocking.

17. **Add `firstOr`/`lastOr` predicate defaults and clearer Optional variants**
    — The query API has several lookup methods already; predicate-based
    `firstOrDefault` and `lastOrDefault` overloads would complete that family.
    Consider names that distinguish an optional result from a caller-supplied
    fallback value.

18. **Improve API examples and feature reference** — Expand the README with
    short examples for CSV writing, JSON traversal, HTTP response handling,
    SQL raw queries, and query laziness/re-iteration. A compact operator
    reference would make the broad API easier to discover than `JQ.help()`
    alone.

## Suggested order

Start with the SQL roadmap reconciliation and safeguards, then add core
aggregates/grouping and JSON serialization. These are high-value improvements
that fit the current API. Streaming SQL/CSV and async HTTP are larger changes
whose resource and error semantics should be designed before implementation.
