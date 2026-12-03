# Warehouse Order Processing System Backend

A simple implementation of an order processing system that uses:

1. Networking with `java.net` to connect a client to a server
2. Database management with a JDBC (MySQL in this case)
3. Handling multiple clients using `ExecutorService`, `BlockingQueue` and `CompletableFuture`s


# Usage
1. Import the database file *warehouseDB.sql* to your local database. 
2. Build *Server.java* and *Database.java* using the `make` command in your first terminal.
3. Build *Client.java* using the `make client` command in your other terminal(s).
4. After you get both the server and the client running you can enter commands in the client:
    - `LIST` to list all products in the database.
    - `STATUS` to track your order by entering orderID.
    - `ORDER` to order a new item by entering productID and quantity.
    - `QUIT` to exit the client.
5. You can then enter `Q` in the server to shut it down.


# Known Issues
*Database.java* can only process one order at a time, which may be improved upon using database transactions but that is out of the scope of the assignment.


## Note
MySQL required, if you have MariaDB or using phpMyAdmin through XAMPP make sure root has an empty password.
