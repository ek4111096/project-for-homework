#!/usr/bin/env bash

set -euo pipefail

# Docker Hub username
DOCKERHUB_USERNAME="ek4111096"

# Local image
LOCAL_IMAGE="nbank-tests:latest"

# Image name and tag for Docker Hub
IMAGE_NAME="nbank-tests"
IMAGE_TAG="1.0"

# Check token
if [[ -z "${DOCKERHUB_TOKEN:-}" ]]; then
    echo "Error: DOCKERHUB_TOKEN is not set"
    exit 1
fi

# Login to Docker Hub
echo "$DOCKERHUB_TOKEN" | docker login \
    --username "$DOCKERHUB_USERNAME" \
    --password-stdin

# Check that local image exists
docker image inspect "$LOCAL_IMAGE" > /dev/null

# Tag image
docker tag "$LOCAL_IMAGE" \
    "$DOCKERHUB_USERNAME/$IMAGE_NAME:$IMAGE_TAG"

# Push image
docker push "$DOCKERHUB_USERNAME/$IMAGE_NAME:$IMAGE_TAG"

echo "Image successfully pushed!"
echo "Pull command:"
echo "docker pull $DOCKERHUB_USERNAME/$IMAGE_NAME:$IMAGE_TAG"