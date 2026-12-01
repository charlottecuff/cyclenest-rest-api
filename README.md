# CycleNest: Cloud-Based Java REST API

A service-oriented bike and equipment rental API built in Java for the **Cloud Computing** module (COMP30231, BSc Mathematics and Computer Science, Nottingham Trent University, 2026). Users can list items, search them, find items near a location with real road distances, and request or cancel rentals.

> University coursework published as a portfolio piece. All code is my own work.

---

## Architecture

```
            ┌───────────────────────────────┐
  client ──▶│  CycleNest REST API (JAX-RS)  │──▶ OSRM routing API
  (curl,    │  Orchestrator on Tomcat       │    (road distances and
   JMeter)  └──────┬───────────────┬────────┘     travel times)
                   │               │
          ┌────────▼──────┐  ┌─────▼──────────┐
          │ MongoDB Atlas │  │ RabbitMQ       │
          │ (item data)   │  │ (async logging)│
          └───────────────┘  └────────────────┘
```

| Component | Role |
|---|---|
| **REST API** (Java, JAX-RS, Tomcat) | Orchestrator exposing the item endpoints |
| **MongoDB Atlas** | Cloud NoSQL storage for items (a local MongoDB container was used during development) |
| **OSRM** | External routing service used to calculate distance and duration to nearby items |
| **RabbitMQ** | Message queue for asynchronous logging |
| **Docker / Docker Compose** | Containerises the API alongside MongoDB and RabbitMQ |

## Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/Orchestrator/items` | List all items |
| GET | `/api/Orchestrator/items/{id}` | Get an item by ID |
| GET | `/api/Orchestrator/items/search` | Search items |
| GET | `/api/Orchestrator/items/nearby?lat=&lon=&maxDistance=` | Items within a distance, with road distance and travel time |
| POST | `/api/Orchestrator/items/{id}/request` | Request an item |
| POST | `/api/Orchestrator/items/{id}/cancel` | Cancel a request |

Example:
```bash
curl "http://localhost:8080/CycleNest/api/Orchestrator/items/nearby?lat=53.4808&lon=-2.2426&maxDistance=50"
```
```json
[{"item":{"itemID":1,"name":"Mountain Bike","category":"Bikes","postcode":"M1 1AA","dailyRate":25,"condition":"Good"},
  "distanceKm":0.0,"durationMinutes":0.0,"distanceType":"driving"}]
```

---

## Testing

### Functional testing
Each endpoint was tested with curl under normal conditions to confirm correct responses.

<img width="1700" height="810" alt="Item search test" src="https://github.com/user-attachments/assets/08825ee9-bcf6-4556-b230-6283da794c34" />

<img width="1696" height="814" alt="Request and cancel tests" src="https://github.com/user-attachments/assets/8733ca8f-f586-474f-be7c-764cee3e470f" />

### Performance testing with Apache JMeter
I used JMeter to test the API's reliability, stability and responsiveness under:
- functional validation of every endpoint
- typical user load
- high-stress conditions with increasing numbers of concurrent users
- long-duration runs to test stability

As the number of concurrent threads increased, response times rose, showing where the service would start to struggle during an unexpected traffic spike.

<img width="1816" height="792" alt="JMeter stress test results" src="https://github.com/user-attachments/assets/43c18bae-147d-4d79-9f61-880ac09647b1" />

The test plan is in [`REST service stress test.jmx`](REST%20service%20stress%20test.jmx).

### Optimisation
**Implemented:** I replaced a "get all items" query with a **nearby-items query**, so the API only calculates routes for relevant items instead of every item in the database.

**Recommended next steps,** based on research into industry practice:
1. **Caching:** cache OSRM responses with a short time-to-live, since nearby queries often repeat
2. **Connection pooling:** configure a MongoDB connection pool to reduce connection overhead under load
3. **Asynchronous logging:** move RabbitMQ logging onto a separate thread pool so it never blocks requests
4. **Parallel processing:** make OSRM calls concurrently with a thread pool
5. **Rate limiting:** throttle requests and return HTTP 429 when capacity is exceeded

---

## Running with Docker

The Docker Compose file starts the API (Tomcat), MongoDB and RabbitMQ on one network, in the right order.

```bash
# set the database connection string (never commit this)
export MONGODB_URI="mongodb+srv://<username>:<password>@<cluster-host>/?retryWrites=true&w=majority"

# build the project
ant clean && ant dist

# build and run the API container
docker build -t cyclenest:latest .
docker run -d --name cyclenest-tomcat -p 8080:8080 -e MONGODB_URI cyclenest:latest
docker logs -f cyclenest-tomcat
```

---

## Security

### Secret found and removed
Before publishing this repository, I reviewed the code and its full Git history and found that an earlier version **hardcoded the MongoDB Atlas connection string, including the database password**. I:
1. **rotated the credentials** in MongoDB Atlas, so the old password no longer works
2. **rewrote the Git history** to remove the secret from every commit, and deleted a stale branch that still contained it
3. **changed the code to read the connection string from the `MONGODB_URI` environment variable**, and added `.env` files to `.gitignore`

The lesson: deleting a secret in a new commit isn't enough, because it stays in the history. In a team setting I would also use secret scanning in CI (for example GitHub secret scanning or gitleaks) and a secrets manager.

### Further improvements for production
- HTTPS/TLS for all API traffic
- Authentication and authorisation for the request and cancel endpoints
- Input validation to prevent NoSQL injection
- Per-user rate limiting to prevent abuse

---

## References
1. Stack Overflow Blog (2021). *Best Practices for Authentication and Authorization for REST APIs.* https://stackoverflow.blog/2021/10/06/best-practices-for-authentication-and-authorization-for-rest-apis/
2. StackHawk. *REST API Security Best Practices.* https://www.stackhawk.com/blog/rest-api-security-best-practices/
3. Svix. *RabbitMQ Docker Setup Guide.* https://www.svix.com/resources/guides/rabbitmq-docker-setup-guide/
4. Businessmap. *What is a Bottleneck in Lean Management.* https://businessmap.io/lean-management/pull/what-is-bottleneck
5. Aalborg University (2014). *Performance Testing of Microservices.* https://projekter.aau.dk/projekter/files/77024192/Thesis_Final.pdf

---

**Charlotte Cuff**, BSc Mathematics and Computer Science (2:1), Nottingham Trent University · [Portfolio](https://charlottecuff.github.io)
