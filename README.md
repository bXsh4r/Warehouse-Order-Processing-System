# current stage
I added the database, it connects to phpmyadmin (you should have xampp running) and can read from the database.

The assignment asks us to implement 4 commands (LIST, STATUS, QUIT, ORDER) I did the first 3 

for now everything is in one file but I'll make a main.java file that starts the program and the database.

currently we both have the same database (warehouseDB.sql) but on two different devices locally so the next step is to have the database on one device (the server) and make it be accesed from another device (the client) and we do this using the networking stuff in lec7.


# current stage -2- 

added server and client classes, client connects to the server which connects to the database, the current problem is sending data as multiline (BufferReader.readLine() obv doesnt work)

## for later:
allow multiple users and concurrency
