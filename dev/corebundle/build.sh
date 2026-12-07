#!/bin/bash

mkdir ../../FoundryEngine
rm -rf build/bundles/*
rm -rf ../../FoundryEngine/bundles/beatback-*
./gradlew buildBundle
rsync -av --delete build/bundles/* ../../FoundryEngine/bundles