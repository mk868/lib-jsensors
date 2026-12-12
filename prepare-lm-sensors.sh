#!/bin/bash

function git_checkout() {
  tag=$1
  url=$2
  dir_name=$3
  if [ -d "$dir_name" ] ; then
    echo "Removing $dir_name"
    rm -rf "$dir_name"
  fi
  git clone --depth 1 --branch "$tag" -c advice.detachedHead=false "$url" "$dir_name"
}

git_checkout V3-6-2 https://github.com/lm-sensors/lm-sensors.git lm-sensors


echo "Done"
