#!/bin/bash

rm -rf build/bundles/*
./gradlew buildBundle
rsync -av --delete build/bundles/* ../../FoundryEngine/bundles