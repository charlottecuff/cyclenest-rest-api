# COMP30231_CWk

**PART C JMeter testing:**
This performance testing phase evaluated the reliability, stability, and responsiveness of the Java-based REST API using Apache JMeter. The objective was to assess API behavior under varying traffic conditions, including:

Functional validation of all endpoints
Typical user load scenarios
High-stress conditions with increased concurrent users
Long-duration operations to test system stability
By simulating realistic and extreme usage patterns, the tests provided valuable insights into response times, throughput, error handling, and overall system resilience. The findings demonstrate both the strengths of the current implementation and opportunities for performance optimization.


CRUD OPERATIONS TEST:
validating that each endpoint works.

@GET -all items

@GET - item search
<img width="1700" height="810" alt="image" src="https://github.com/user-attachments/assets/08825ee9-bcf6-4556-b230-6283da794c34" />

@GET - get item by ID
curl http://localhost:8080/CycleNest/api/Orchestrator/items/i00001
{"id":"1","itemID":1,"ownerID":123,"name":"Mountain Bike","category":"Bikes","postcode":"M1 1AA","latlatitude":53.4808,"longitude":-2.2426,"location":0.0,"dailyRate":25,"availability":false,"condition":"Good","description":"Perfect for trails and rough terrain","_id":null}%      

@GET - items nearby 
charlotte@Charlottes-MacBook-Air-M4 ~ % curl "http://localhost:8080/CycleNest/api/Orchestrator/items/nearby?lat=53.4808&lon=-2.2426&maxDistance=50"
[{"item":{"id":"1","itemID":1,"ownerID":123,"name":"Mountain Bike","category":"Bikes","postcode":"M1 1AA","latlatitude":53.4808,"longitude":-2.2426,"location":0.0,"dailyRate":25,"availability":false,"condition":"Good","description":"Perfect for trails and rough terrain","_id":null},"distanceKm":0.0,"durationMinutes":0.0,"distanceType":"driving"}]%           

@POST - request item
charlotte@Charlottes-MacBook-Air-M4 ~ % curl -X POST http://localhost:8080/CycleNest/api/Orchestrator/items/i00001/request \
  -H "Content-Type: application/json"
{"message":"Item requested successfully"}%                                                                              charlotte@Charlottes-MacBook-Air-M4 ~ % 

@POST - cancel item
curl -X POST http://localhost:8080/CycleNest/api/Orchestrator/items/i00001/cancel \   
  -H "Content-Type: application/json"
{"message":"Request cancelled successfully"}%   
charlotte@Charlottes-MacBook-Air-M4 ~ % 
<img width="1696" height="814" alt="image" src="https://github.com/user-attachments/assets/8733ca8f-f586-474f-be7c-764cee3e470f" />

PERFORMANCE TESTING:
I tested my system using a stress test and slowly increased the amount of user threads that where pulling and pushing requestion from the database and endpoints. From looking at my findings i found that the higher number of threads lead to a slower response time. Sometimes services can expirence an unexpected high volumes of users through popular demand and cause the service to timeout. 
From carrying out research i have found so popular pratises that are used to reduce the chances of the service throttleing.

<img width="1816" height="792" alt="image" src="https://github.com/user-attachments/assets/43c18bae-147d-4d79-9f61-880ac09647b1" />

**PART D:**
containersation of my REST API:
for part D i have decided to containerise my REST API, as they are foundation of mordern could deployments. They allow my system to contain all the beneficial packages and all its dependencies into a consistent, isolated environment, ensuring it runs identically across machines. This simplifies deployment, improves reproducibility, avoids dependency conflicts, and aligns with modern cloud-native development practices. For my coursework, it also makes the system easier to test, evaluate, and deploy using standard tools such as Docker.

I was also able to create docker file, and a docker-compose.yaml, which built a 

key docker termial inputs:
#builds and cleans my project
ant clean && ant dist
# stops and removes the old REST service
docker stop cyclenest-tomcat && docker rm cyclenest-tomcat
# builds the latest veriosn of the docker-compose.yaml
docker build -t cyclenest:latest .
# runs the tomcat server
docker run -d --name cyclenest-tomcat -p 8080:8080 cyclenest:latest
# runs the logs
docker logs -f cyclenest-tomcat

another area that i could have improved my project could have been in the sercuirty of the 

**REFERNCES:**
https://stackoverflow.blog/2021/10/06/best-practices-for-authentication-and-authorization-for-rest-apis/
https://www.stackhawk.com/blog/rest-api-security-best-practices/
https://www.svix.com/resources/guides/rabbitmq-docker-setup-guide/#:~:text=By%20using%20Docker%2C%20you%20can,single%20node%20and%20a%20cluster
https://businessmap.io/lean-management/pull/what-is-bottleneck
https://projekter.aau.dk/projekter/files/77024192/Thesis_Final.pdf


