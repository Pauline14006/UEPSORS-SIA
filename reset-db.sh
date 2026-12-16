#!/usr/bin/env bash
# Resets the UEP SORS demo database: deletes the local file; the app reloads the clean sample data on start.
cd "$(dirname "$0")"
./stop.sh
sleep 2
rm -f backend/data/sorsdb.mv.db backend/data/sorsdb.trace.db
echo "Database deleted. Starting the app again..."
./run.sh
