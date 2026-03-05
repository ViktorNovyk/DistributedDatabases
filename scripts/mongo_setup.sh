#!/bin/bash
set -euo pipefail

for i in {1..30}; do
  if mongosh --quiet --host mongo1:27017 --eval 'db.adminCommand({ ping: 1 }).ok' | grep -q '^1$'; then
    break
  fi
  sleep 2
done

if mongosh --quiet --host mongo1:27017 --eval 'rs.status().ok' 2>/dev/null | grep -q '^1$'; then
  echo "Replica set already initialized."
  exit 0
fi

mongosh --host mongo1:27017 <<'EOF'
  var desired = {
    "_id": "myReplicaSet",
    "version": 1,
    "members": [
      {
        "_id": 0,
        "host": "mongo1:27017",
        "priority": 1
      },
      {
        "_id": 1,
        "host": "mongo2:27017",
        "priority": 1
      },
      {
        "_id": 2,
        "host": "mongo3:27017",
        "priority": 1
      }
    ]
  };

  rs.initiate(desired);
EOF
