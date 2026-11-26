#!/bin/sh
set -eu

api=http://127.0.0.1:8080
until curl -fsS "$api/pipelines" -o /dev/null; do
    sleep 1
done

# The manager persists resources across boots.
create_resource() {
    if curl -fs "$api/$2" -o /dev/null; then
        return
    fi
    curl --fail-with-body -sS -H 'Content-Type: application/json' \
        --data-binary "$3" "$api/$1"
}

create_resource schemas schemas/vehicle_busmirror '{
    "name": "vehicle_busmirror",
    "revision": 1,
    "type": "busmirror",
    "props": {
      "schema_path": "/etc/veloflux/vehicle-busmirror.zip"
    }
  }'

create_resource streams streams/describe/vehicle_input '{
    "name": "vehicle_input",
    "revision": 1,
    "type": "mqtt",
    "schema": { "ref": "vehicle_busmirror" },
    "props": {
      "broker_url": "tcp://127.0.0.1:1883",
      "topic": "vehicle/busmirror",
      "qos": 0
    },
    "shared": false,
    "decoder": { "type": "busmirror", "props": {} }
  }'

create_resource pipelines pipelines/busmirror_to_kura '{
    "id": "busmirror_to_kura",
    "revision": 1,
    "sql": "SELECT `can2__200__FL` AS speed FROM vehicle_input",
    "sinks": [
      {
        "id": "viss_output",
        "type": "kura",
        "props": {
          "addr": "http://127.0.0.1:50053",
          "mapping_path": "/etc/veloflux/kura_mapping.json"
        }
      }
    ]
  }'

status=$(curl -fsS "$api/pipelines/busmirror_to_kura" | jq -er .status)
if [ "$status" != running ]; then
    curl --fail-with-body -sS -X POST "$api/pipelines/busmirror_to_kura/start"
fi
