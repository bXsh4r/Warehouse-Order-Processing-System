# current stage

many clients can connect to the server but only 5 can execute commands at a time, we use a `BlockingQueue` to manage clients, a client will remain in the queue untill it executes the *QUIT* command.

## TODO:
- test the current stage
- add *ORDER* command
- add synchronization products in the database because multiple clients will eventually want to alter them (*ORDER* them)
