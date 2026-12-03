#include <iostream>
#include <memory>
#include <regex>
#include <thrift/transport/TSocket.h>
#include <thrift/transport/TTransportUtils.h>
#include <thrift/protocol/TBinaryProtocol.h>
#include "gen-cpp/Calculadora.h"

using namespace std;
using namespace apache::thrift;
using namespace apache::thrift::protocol;
using namespace apache::thrift::transport;
using namespace Calculadora;

int main() {
    shared_ptr<TTransport> socket(new TSocket("localhost", 9090));
    shared_ptr<TTransport> transport(new TBufferedTransport(socket));
    shared_ptr<TProtocol> protocol(new TBinaryProtocol(transport));

    CalculadoraClient client(protocol);

    try {
        transport->open();

        client.ping();
        string expresion;
        while (true) {
            cout << "Ingrese la operación o 'salir' para terminar: ";
            getline(cin, expresion);
            
            if (expresion == "salir") {
                break;
            }

            smatch match;
            regex basic_op(R"((\d+)\s*([+\-*/])\s*(\d+))");
            regex fact_op(R"(fact\((\d+)\))");
            regex mcd_op(R"(mcd\(([\d, ]+)\))");
            regex mcm_op(R"(mcm\(([\d, ]+)\))");

            if (regex_match(expresion, match, basic_op)) {
                int num1 = stoi(match[1].str());
                int num2 = stoi(match[3].str());
                char op = match[2].str()[0];

                int result = 0;
                switch (op) {
                    case '+':
                        result = client.suma(num1, num2);
                        break;
                    case '-':
                        result = client.resta(num1, num2);
                        break;
                    case '*':
                        result = client.multiplicacion(num1, num2);
                        break;
                    case '/':
                        result = client.division(num1, num2);
                        break;
                }
                cout << "Resultado: " << result << endl;
            } 
            else if (regex_match(expresion, match, fact_op)) {
                int num = stoi(match[1].str());
                int result = client.factorial(num);
                cout << "Resultado: " << result << endl;
            } 
            else if (regex_match(expresion, match, mcd_op)) {
                string numbers = match[1].str();
                replace(numbers.begin(), numbers.end(), ',', ' ');
                istringstream iss(numbers);
                int a, b, c, d;
                iss >> a >> b >> c >> d;
                int result = client.mcd(a, b, c, d);
                cout << "Resultado MCD: " << result << endl;
            }
            else if (regex_match(expresion, match, mcm_op)) {
                string numbers = match[1].str();
                replace(numbers.begin(), numbers.end(), ',', ' ');
                istringstream iss(numbers);
                int a, b, c, d;
                iss >> a >> b >> c >> d;
                int result = client.mcm(a, b, c, d);
                cout << "Resultado MCM: " << result << endl;
            }
            else {
                cout << "Operación no válida." << endl;
            }
        }
        transport->close();
    } catch (const TException &tx) {
        cout << "Error: " << tx.what() << endl;
    }

    return 0;
}
