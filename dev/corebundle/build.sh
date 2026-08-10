#!/bin/bash

./gradlew buildBundle
rsync -av --delete build/bundles/* ../../FoundryEngine/bundles