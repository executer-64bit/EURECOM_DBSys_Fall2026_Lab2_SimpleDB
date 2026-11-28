## To run all tests defined under src/test/java:

./gradlew test

## To run an entire test class:

./gradlew test --tests simpledb.TestBufferMgrNaive

## To run a specific test method within a class:

./gradlew test --tests simpledb.TestBufferMgrNaive.testEvictsFirstAvailableFirst
