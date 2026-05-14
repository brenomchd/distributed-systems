import pickle, os              #-
from socket   import *         #-
from time     import sleep     #-
from random   import *         #-
from constRPC import *         #-
#-
from client   import *         #-
from server   import *         #-
from dbclient import *         #-

pid = os.fork()
if pid == 0:
  client2   = Client(CLIENT2)               # create a new client
  data      = client2.recvAny()             # block until data is sent
  dbClient2 = pickle.loads(data)            # receive reference
  dbClient2.appendData('Client 2')          # append data to same list
  sleep(5) #-
  print (dbClient2.getValue()) #-
  client2.sendTo(HOST,PORT, pickle.dumps([STOP])) #-
  os._exit(0) #-