import pickle, os              #-
from socket   import *         #-
from time     import sleep     #-
from random   import *         #-
from constRPC import *         #-
#-
from client   import *         #-
from server   import *         #-
from dbclient import *         #-
#-
pid = os.fork() #-
if pid == 0: #-
  server = Server(PORT) #-
  server.run() #-
  os._exit(0) #-