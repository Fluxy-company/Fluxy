#!/bin/sh
set -e

instance=$(printf '%s' "${FRONTEND_INSTANCE:-}" | tr -cd 'A-Za-z0-9_-')
sed -i "s/__FRONTEND_INSTANCE__/${instance}/" /usr/share/nginx/html/index.html
