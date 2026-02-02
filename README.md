# COMP30231_CWk

PART C JMeter testing:
This performance testing phase of my project focused on evaluating the reliability, stability, and responsiveness of the Java‑based REST API using Apache JMeter. The goal was to understand how the API behaves under different traffic conditions, including functional validation, typical user load, high‑stress scenarios, and long‑duration operation. By simulating a range of realistic and extreme usage patterns, the tests revealed key insights into response times, throughput, error handling, and the overall resilience of the system. These findings highlight both the strengths of the current implementation and the areas where performance optimisations could further improve the API’s robustness.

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
here i will be testing the breaking or bottelneck of my system and finding areas that is can 


PART D:
containersation of my REST API:
for part D i have decided to containerise my REST API, as they are foundation of mordern could deployments. They allow my system to contain all the beneficial packages and all its dependencies into a consistent, isolated environment, ensuring it runs identically across machines. This simplifies deployment, improves reproducibility, avoids dependency conflicts, and aligns with modern cloud-native development practices. For my coursework, it also makes the system easier to test, evaluate, and deploy using standard tools such as Docker.

I was also able to create 

https://stackoverflow.blog/2021/10/06/best-practices-for-authentication-and-authorization-for-rest-apis/
https://www.stackhawk.com/blog/rest-api-security-best-practices/
https://www.svix.com/resources/guides/rabbitmq-docker-setup-guide/#:~:text=By%20using%20Docker%2C%20you%20can,single%20node%20and%20a%20cluster
