name: Build Meteor Addon

on:
  push:
    branches: [ "main", "master" ]
  workflow_dispatch: # Позволяет запускать сборку вручную кнопкой

jobs:
  build:
    runs-on: ubuntu-latest

    steps:
    - name: Checkout Repository
      uses: actions/checkout@v4

    - name: Set up JDK 21
      uses: actions/setup-java@v4
      with:
        java-version: '21'
        distribution: 'temurin'

    - name: Setup Gradle
      uses: gradle/actions/setup-gradle@v4

    - name: Build Mod with Gradle
      run: chmod +x gradlew && ./gradlew build
      # Если файла gradlew нет в репозитории, GitHub сам сгенерирует обертку:
      continue-on-error: true

    - name: Alternative Build (if wrapper missing)
      run: gradle build
      if: failure() || success()

    - name: Upload Finished Mod (.JAR)
      uses: actions/upload-artifact@v4
      with:
        name: Automacing-Jar-File
        path: build/libs/*.jar
        
