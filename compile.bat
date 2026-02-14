@REM javac -extdirs lib/ core/*.java
@REM javac -extdirs lib/ movement/*.java
@REM javac -extdirs lib/ report/*.java
@REM javac -extdirs lib/ routing/*.java
@REM javac -extdirs lib/ gui/*.java
@REM javac -extdirs lib/ input/*.java
@REM javac -extdirs lib/ applications/*.java
@REM javac -extdirs lib/ interfaces/*.java

javac -cp "lib/*;." core/*.java movement/*.java report/*.java routing/*.java gui/*.java input/*.java applications/*.java interfaces/*.java