# current stage

many clients can connect to the server and can execute commands, we use a `BlockingQueue` to manage orders.

clients can order products using the `ORDER` command which will update the database and add an order row to the database and return its *ID* and they can check their progress using the `STATUS` command

## TODO:
- test the current stage and improve it
