# Warehouse Order Processing System Backend

A simple implementation of an order processing system that uses:

1. Networking with `java.net` to connect a client to a server
2. Database management with a JDBC (MySQL in this case)
3. Handling multiple clients using `ExecutorService`, `BlockingQueue` and `CompletableFuture`s



# Known Issues
Out of the three threads in `Server.java`, only one of them can process an order which may be improved upon using database transactions but that is out of the scope of the assignment.
