#!/bin/bash

rm build/bundles/*
./gradlew buildBundle
rsync -av --delete build/bundles/* ../../FoundryEngine/bundles