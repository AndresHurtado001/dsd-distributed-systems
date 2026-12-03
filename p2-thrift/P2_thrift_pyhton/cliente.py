import re
import socket

from calculadora import Calculadora

from thrift import Thrift
from thrift.transport import TSocket
from thrift.transport import TTransport
from thrift.protocol import TBinaryProtocol

transport = TSocket.TSocket("localhost", 9090)
transport = TTransport.TBufferedTransport(transport)
protocol = TBinaryProtocol.TBinaryProtocol(transport)

client = Calculadora.Client(protocol)

transport.open()

print("hacemos ping al server")
client.ping()

while True:
    expresion = input("Ingrese una expresión (o 'salir' para terminar): ")
    if expresion.lower() == 'salir':
        break

    try:
        resultado = client.procesar_op(expresion)
        print(f"Resultado de '{expresion}' = {resultado}")
    except Thrift.TException as tx:
        print(f"Error: {tx.message}")


transport.close()
