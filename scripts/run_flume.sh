#!/bin/bash

# Movie Recommendation System - Flume Agent Startup Script
# This script starts the Flume agent to collect movie rating data

# Configuration
FLUME_HOME=${FLUME_HOME:-/opt/flume}
AGENT_NAME="movieAgent"
CONF_FILE="$(dirname "$0")/../flume/flume-conf.properties"

# Check Flume home
if [ ! -d "$FLUME_HOME" ]; then
    echo "ERROR: FLUME_HOME not found at $FLUME_HOME"
    echo "Please set FLUME_HOME environment variable"
    exit 1
fi

# Check configuration file
if [ ! -f "$CONF_FILE" ]; then
    echo "ERROR: Configuration file not found at $CONF_FILE"
    exit 1
fi

# Create spooldir if not exists
SPOOL_DIR="/data/flume/spooldir"
mkdir -p "$SPOOL_DIR"

echo "=========================================="
echo "  Movie Recommendation System"
echo "  Starting Flume Agent: $AGENT_NAME"
echo "=========================================="
echo "Flume Home: $FLUME_HOME"
echo "Config File: $CONF_FILE"
echo "Spool Directory: $SPOOL_DIR"
echo "HDFS Output: hdfs://localhost:9000/user/hadoop/movie_ratings/raw"
echo ""

# Start Flume agent
echo "Starting Flume agent..."
cd "$FLUME_HOME"
bin/flume-ng agent \
    --conf conf \
    --conf-file "$CONF_FILE" \
    --name $AGENT_NAME \
    -Dflume.root.logger=INFO,console

# Check if agent started successfully
if [ $? -eq 0 ]; then
    echo "Flume agent started successfully!"
else
    echo "ERROR: Failed to start Flume agent"
    exit 1
fi
