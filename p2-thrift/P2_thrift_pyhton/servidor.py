import glob
import sys
import re

from calculadora import Calculadora

from thrift.transport import TSocket
from thrift.transport import TTransport
from thrift.protocol import TBinaryProtocol
from thrift.server import TServer

import logging

logging.basicConfig(level=logging.DEBUG)


class CalculadoraHandler:
    def __init__(self):
        self.log = {}

    def ping(self):
        print("me han hecho ping()")

    def suma(self, n1, n2):
        print("sumando " + str(n1) + " con " + str(n2))
        return n1 + n2

    def resta(self, n1, n2):
        print("restando " + str(n1) + " con " + str(n2))
        return n1 - n2
    
    def multiplicacion(self,n1,n2):
        print("multiplicando " + str(n1) + " con " + str(n2))
        return n1 * n2
    
    def division(self,n1,n2):
        print("dividiendo " + str(n1) + " entre" + str(n2))
        if n2 == 0:
            print("Error: No se puede dividir entre cero.")
            return None  # O puedes devolver un valor especial como 'None' o lanzar una excepción
        return n1 / n2

    
    def factorial(self,n):
        print("calculando factorial de " + str(n))
        if n == 0:
            return 1
        else:
            return n * self.factorial(n - 1)

    def mcd(self,a,b,c,d):
        print("calculando mcd de " ,a,b,c,d)
        return self._mcd(a , self._mcd(b , self._mcd(c,d)))
    
    def _mcd(self, a, b):
        while b != 0:
            a, b = b, a % b
        return a
        
    def mcm(self, a, b, c, d):
        print("Calculando MCM de", a, b, c, d)
        # Calculamos el MCM de los cuatro números en una sola función
        return self._mcm(a, self._mcm(b, self._mcm(c, d)))

    def _mcm(self, a, b):
        # Fórmula para el MCM: (a * b) // MCD(a, b)
        return a * b // self._mcd(a, b)
    
    def procesar_op(self, expresion):
        operadores = {'+' : self.suma, '-' : self.resta ,
                     '*' : self.multiplicacion, '/': self.division}
        # Verificar si la expresión es de tipo MCM o MCD
        mcm_match = re.match(r'mcm\(([\d, ]+)\)', expresion)
        mcd_match = re.match(r'mcd\(([\d, ]+)\)', expresion)

        if mcm_match:
            numeros = list(map(int, mcm_match.group(1).split(',')))
            return self.mcm(*numeros)

        elif mcd_match:
            numeros = list(map(int, mcd_match.group(1).split(',')))
            return self.mcd(*numeros)
        
        # Verificar si la expresión es de tipo factorial
        fact_match = re.match(r'fact\((\d+)\)', expresion)
        if fact_match:
            numero = int(fact_match.group(1))
            return self.factorial(numero)
        
        # Operaciones básicas (+, -, *, /)
        match = re.match(r'(\d+)\s*([+\-*/])\s*(\d+)', expresion)
        if match:
            # Extraer los números y el operador de la expresión
            num1, op, num2 = match.groups()
            num1, num2 = int(num1), int(num2)
            if op in operadores:
                return operadores[op](num1, num2)
                
            else:
                print("Operador no soportado")
    
    
    

if __name__ == "__main__":
    handler = CalculadoraHandler()
    processor = Calculadora.Processor(handler)
    transport = TSocket.TServerSocket(host="127.0.0.1", port=9090)
    tfactory = TTransport.TBufferedTransportFactory()
    pfactory = TBinaryProtocol.TBinaryProtocolFactory()

    server = TServer.TSimpleServer(processor, transport, tfactory, pfactory)

    print("iniciando servidor...")
    server.serve()
    print("fin")
