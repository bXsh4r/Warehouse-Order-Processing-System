# current stage

many clients can connect to the server but only 5 can execute commands at a time, we use a `BlockingQueue` to manage clients, a client will remain in the queue until it executes the *QUIT* command.

clients can order products using the `ORDER` command which will update the database and add an order row to the database and return its *ID* and they can check their progress using the `STATUS` command

## TODO:
- test the current stage
- add synchronization products in the database because multiple clients will eventually want to alter them (*ORDER* them)
