#include <iostream>
#include <cmath>
#include <memory>
#include <thrift/concurrency/ThreadManager.h>
#include <thrift/concurrency/ThreadFactory.h>
#include <thrift/protocol/TBinaryProtocol.h>
#include <thrift/server/TSimpleServer.h>
#include <thrift/server/TThreadPoolServer.h>
#include <thrift/server/TThreadedServer.h>
#include <thrift/transport/TServerSocket.h>
#include <thrift/transport/TSocket.h>
#include <thrift/transport/TTransportUtils.h>
#include <thrift/TToString.h>

#include "gen-cpp/Calculadora.h"

using namespace std;
using namespace Calculadora;
using namespace apache::thrift;
using namespace apache::thrift::concurrency;
using namespace apache::thrift::protocol;
using namespace apache::thrift::transport;
using namespace apache::thrift::server;


class CalculadoraHandler : public CalculadoraIf {
public:
    CalculadoraHandler() = default;

    void ping() override {
        cout << "Me han hecho ping()" << endl;
    }

    int32_t suma(int32_t num1, int32_t num2) override {
        cout << "Sumando " << num1 << " con " << num2 << endl;
        return num1 + num2;
    }

    int32_t resta(int32_t num1, int32_t num2) override {
        cout << "Restando " << num1 << " con " << num2 << endl;
        return num1 - num2;
    }

    int32_t multiplicacion(int32_t num1, int32_t num2) override {
        cout << "Multiplicando " << num1 << " con " << num2 << endl;
        return num1 * num2;
    }

    int32_t division(int32_t num1, int32_t num2) override {
        if (num2 == 0) {
            cout << "Error: No se puede dividir entre cero." << endl;
            return 0; 
        }
        cout << "Dividiendo " << num1 << " entre " << num2 << endl;
        return num1 / num2;
    }

    int32_t factorial(int32_t num1) override {
        cout << "Calculando factorial de " << num1 << endl;
        if (num1 == 0) return 1;
        int32_t result = 1;
        for (int i = 1; i <= num1; ++i) {
            result *= i;
        }
        return result;
    }

    int32_t mcd(int32_t a, int32_t b) {
        while (b != 0) {
            int32_t temp = b;
            b = a % b;
            a = temp;
        }
        return abs(a); 
    }

    int32_t mcd(int32_t num1, int32_t num2, int32_t num3, int32_t num4) override {
        return mcd(mcd(mcd(num1, num2), num3), num4);
    }

    int32_t mcm(int32_t num1, int32_t num2, int32_t num3, int32_t num4) override {
        return (num1 * num2 * num3 * num4) / mcd(num1, num2, num3, num4);
    }
};

// Servidor principal
int main() {
    int port = 9090;
    shared_ptr<CalculadoraHandler> handler(new CalculadoraHandler());
    shared_ptr<TProcessor> processor(new CalculadoraProcessor(handler));
    shared_ptr<TServerTransport> serverTransport(new TServerSocket(port));
    shared_ptr<TTransportFactory> transportFactory(new TBufferedTransportFactory());
    shared_ptr<TProtocolFactory> protocolFactory(new TBinaryProtocolFactory());
   
    TSimpleServer server(processor, serverTransport, transportFactory, protocolFactory);

    cout << "Iniciando servidor en el puerto " << port << "..." << endl;
    server.serve();
    return 0;
}
