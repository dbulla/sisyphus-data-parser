#!/bin/sh

#  List all types of stuff in the JSON file (tracks, playlists, queues, ets):
cat sisbot-server/sisbot/content/status.json | jq -r '.[].t' | sort -u