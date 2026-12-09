approach taken
=====

Coded using intellij community with the cline agentic coding tool setup to use the free LLM cline-free/nemotron-3.5-super-v1

Analyzed java code with tools available.
Analyzed OpenAPI.yaml using google gemini: quite a few issues were hightlighted. I fixed a couple of the issues which I found annoying.

I commited to git changes individually 


GET /customers?page=0&size=20              # first 20 customers
GET /customers?query=john&page=0&size=50   # 50 customers whose name contains "john"
GET /orders?page=1&size=10                 # second page of 10 orders




### should have 
- run tests after each change as initial change required modifications to OpenAPI.yaml and controller code.
- use cline to generate commit messages and feature branches


### todo
- solved build warning with @EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)


__Root causes identified:__'''2026-12-09T15:39:03.900+13:00  WARN 48272 --- [nio-8080-exec-1] ration$PageModule$WarningLoggingModifier : Serializing PageImpl instances as-is is not supported, meaning that there is no guarantee about the stability of the resulting JSON structure!
  For a stable JSON structure, please use Spring Data's PagedModel (globally via @EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO))
  or Spring HATEOAS and Spring Data's PagedResourcesAssembler as documented in https://docs.spring.io/spring-data/commons/reference/repositories/core-extensions.html#core.web.pageables.
  ```





__Root causes identified:__

1. __No pagination__ — `GET /customers` and `GET /orders` call `findAll()`, fetching *every* row. Over a high-latency DB link, transferring thousands of rows is expensive.
2. __N+1 lazy-loading problem__ — `Customer.orders` is `FetchType.LAZY`, but `CustomerDTO.orders` forces MapStruct to touch `customer.getOrders()` for every customer → 1 query + N extra queries. Same for `Order.customer` → `OrderDTO.customer`.
3. __Full entities fetched__ — `findAll()` selects all columns, but DTOs only need a subset (id, name, description).


__Plan implemented:__ Add pagination (`Pageable`) to both list endpoints, fix N+1 with `@EntityGraph` join-fetches, project only needed columns via JPQL constructor expressions, and add Spring caching to GET-by-ID endpoints.



__4. Spring caching for GET-by-ID__ — `GET /orders/{id}` and new `GET /customers/{id}` are annotated with `@Cacheable`, eliminating repeated DB hits for the same ID.

__How caching works:__
- `StoreApplication` annotated with `@EnableCaching`; `spring-boot-starter-cache` dependency added.
- Cache regions `orders` and `customers` declared in `application.yaml` (`spring.cache.cache-names`).
- `GET /orders/{id}` → `@Cacheable(value = "orders", key = "#id")`: first request hits the DB and caches the `ResponseEntity<OrderDTO>`; subsequent requests for the same ID are served from cache with zero DB round trips.
- `GET /customers/{id}` → `@Cacheable(value = "customers", key = "#id")`: same behaviour for customers.
- Both `200 OK` and `404 Not Found` responses are cached, so even repeated lookups of non-existent IDs avoid the DB.

__Note on cache invalidation:__
There is currently no `@CacheEvict` on the `POST` create endpoints. Since new entities receive new IDs, this is not strictly necessary for creation. However, if `PUT /{id}` or `PATCH /{id}` update endpoints are added later, you must add `@CacheEvict(value = "orders|customers", key = "#id")` to those endpoints to prevent stale cached data from being served after an update.



- __`@Cacheable` on get-by-id endpoints__ — `GET /orders/{id}` (and a `GET /customers/{id}` if you add one) are read-heavy and idempotent. Adding Spring caching (`spring-boot-starter-cache` + `@EnableCaching` + `@Cacheable`) would eliminate DB hits for repeated lookups of the same ID.




- __Read replica__ — If Postgres supports replication, route read traffic (`GET` endpoints) to a replica to reduce load on the primary.

- __HikariCP pool sizing__ — With high latency, a larger connection pool allows more concurrent in-flight queries, hiding network latency. Tune `spring.datasource.hikari.maximumPoolSize`.


__Task 4: Products Endpoint__

Implemented `/products` endpoint to model products which appear in an order:

**Entity & Relationship:**
- New `Product` entity (id, description)
- Many-to-many relationship between `Order` and `Product` via `order_product` join table
- `Order` entity updated with `List<Product> products` field

**Endpoints:**
- `POST /products` — create a product (returns 201 Created)
- `GET /products` — return all products (paginated), each with list of order IDs containing them
- `GET /products/{id}` — return a specific product with `@Cacheable` caching, including list of order IDs containing it

**Order endpoint update:**
- `GET /orders` and `GET /orders/{id}` now include `List<ProductOrderDTO> products` in the response

**DTOs:**
- `ProductDTO` — id, description, orderIds (list of order IDs containing this product)
- `ProductOrderDTO` — id, description (truncated product for order responses)

**Database:**
- New Liquibase changeSet `db.changelog-3.yaml` with `schema_products.sql` (product + order_product tables) and `data_products.sql` (sample data)
- Added `products` cache region to `application.yaml`
