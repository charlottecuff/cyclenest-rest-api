# Use Tomcat base image with JDK 17
FROM tomcat:9.0-jdk21

# Remove default Tomcat webapps
RUN rm -rf /usr/local/tomcat/webapps/*

# Copy WAR file to Tomcat webapps directory
COPY dist/CycleNest.war /usr/local/tomcat/webapps/CycleNest.war

# Copy environment configuration
COPY .env /usr/local/tomcat/.env

# Install curl for healthcheck
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

# Expose Tomcat port
EXPOSE 8080

# Set Java memory options
ENV CATALINA_OPTS="-Xms512m -Xmx1024m"

# Health check to verify API is responding
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/CycleNest/api/Orchestrator/items || exit 1

# Start Tomcat
CMD ["catalina.sh", "run"]