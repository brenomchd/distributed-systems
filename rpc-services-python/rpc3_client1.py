import pickle, os              
from socket   import *         
from time     import sleep     
from random   import *         
from constRPC import *         

from client   import *         
from server   import *         
from dbclient import *         


pid = os.fork()
if pid == 0:
  client1   = Client(CLIENT1)            
  dbClient1 = DBClient(HOST, PORT)        
  dbClient1.create()                     
  dbClient1.appendData('Client 1')       
  
  sleep(2)
  client1.sendTo(HOSTCL2, CLIENT2, dbClient1)
  os._exit(0)