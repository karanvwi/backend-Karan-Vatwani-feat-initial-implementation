#!/bin/bash
set -e

# Configuration
PROJECT_ID="project-44908c95-813a-46c2-852"
REGION="europe-west3"
SERVICE_NAME="backend-assignment"
SQL_INSTANCE="car-rental-db-eu"
DB_NAME="deliverydb"

echo "Using Project: $PROJECT_ID"

# 1. Create Database if strictly necessary (usually manual step, but trying here). 
# This command might fail if the DB exists, so we allow failure or check
echo "Creating database $DB_NAME in instance $SQL_INSTANCE..."
gcloud sql databases create $DB_NAME --instance=$SQL_INSTANCE || echo "Database might already exist, proceeding..."

# 2. Build the container image using Cloud Build
IMAGE_URI="gcr.io/$PROJECT_ID/$SERVICE_NAME"
echo "Building image $IMAGE_URI..."
gcloud builds submit --tag $IMAGE_URI

# 3. Deploy to Cloud Run
# We point INVOICE_SERVICE_URL to the loopback mock endpoint
# We configure DB to use Cloud SQL socket
# Note: Spring Cloud GCP handles the DB connection cleanly if we set spring.cloud.gcp.sql.database-name and spring.cloud.gcp.sql.instance-connection-name
INSTANCE_CONNECTION_NAME="$PROJECT_ID:$REGION:$SQL_INSTANCE"

echo "Deploying to Cloud Run..."
gcloud run deploy $SERVICE_NAME \
  --image $IMAGE_URI \
  --platform managed \
  --region $REGION \
  --allow-unauthenticated \
  --add-cloudsql-instances $INSTANCE_CONNECTION_NAME \
  --set-env-vars "SPRING_PROFILES_ACTIVE=prod" \
  --set-env-vars "SPRING_CLOUD_GCP_SQL_INSTANCE_CONNECTION_NAME=$INSTANCE_CONNECTION_NAME" \
  --set-env-vars "SPRING_CLOUD_GCP_SQL_DATABASE_NAME=$DB_NAME" \
  --set-env-vars "SPRING_DATASOURCE_USERNAME=user" \
  --set-env-vars "SPRING_DATASOURCE_PASSWORD=password" \
  --set-env-vars "INVOICE_SERVICE_URL=http://localhost:8080/mock/v1/invoices" \
  --memory 1024Mi

echo "Deployment complete!"
