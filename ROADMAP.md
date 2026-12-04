### === javaq Roadmap (v1.4 -> v2.0) ===

## [x] v1.4 - Core JQ (in-memory LINQ) + SQL (fluent JDBC CRUD & record mapping) published to Maven Central

## [X] Step 1: Sandbox Verification
    - Pull io.github.schlaffer-benjamin:javaq:1.4 in a fresh project from Maven Central
    - Note any rough edges in the API or ergonomics

## [ ] Step 2: CSV Query Engine (JQ.csv) v1.5
    - Parse RFC-4180 CSV/TSV lazily (handling quoted commas/newlines)
    - Support headers, where/orderBy/limit, and reuse SQL's record/class row mapper

## [ ] Step 3: Filesystem & Log Query Engine (JQ.files / JQ.lines) v1.6
    - Fluent directory traversal (recursive, extension, size, modified date filters)
    - Lazy line-by-line file querying with automatic stream closing

## [ ] Step 4: Zero-Dependency JSON Parser & Query Engine (JQ.json) v1.7
    - Lightweight recursive-descent JSON parser (JsonNode: object, array, primitives)
    - Fluent path navigation and filtering bridged directly into JQ<JsonNode>

## [ ] Step 5: HTTP Query Wrapper (JQ.http) v1.8
    - Fluent wrapper over java.net.http.HttpClient (headers, query params, auth)
    - Pipe responses directly into .asJson(), .asCsv(), or .asLines()

## [ ] Step 6: SQL & Release Polish v2.0
    - Add JOIN, GROUP BY/aggregations, and SQL.transaction(...) blocks
    - Bump version in pom.xml, update README, tag release, and deploy via .\mvnw.cmd clean deploy