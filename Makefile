build:
	java -cp ".:lib/mysql-connector-j-26.10.0.jar" Server.java Database.java

client:
	java Client.java
