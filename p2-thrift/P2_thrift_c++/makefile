THRIFT = thrift
THRIFT_FILE = calculadora.thrift
GEN_DIR = gen-cpp

CXX = g++
CXXFLAGS = -std=c++11
LIBS = -lthrift

SERVER_SRC = servidor.cpp $(GEN_DIR)/Calculadora.cpp $(GEN_DIR)/calculadora_types.cpp
CLIENT_SRC = cliente.cpp $(GEN_DIR)/Calculadora.cpp $(GEN_DIR)/calculadora_types.cpp

SERVER_BIN = servidor
CLIENT_BIN = cliente

all: $(SERVER_BIN) $(CLIENT_BIN)

$(GEN_DIR):
	$(THRIFT) --gen cpp $(THRIFT_FILE)

$(SERVER_BIN): $(GEN_DIR) $(SERVER_SRC)
	$(CXX) $(CXXFLAGS) -o $(SERVER_BIN) $(SERVER_SRC) $(LIBS)

$(CLIENT_BIN): $(GEN_DIR) $(CLIENT_SRC)
	$(CXX) $(CXXFLAGS) -o $(CLIENT_BIN) $(CLIENT_SRC) $(LIBS)

clean:
	rm -rf $(GEN_DIR) $(SERVER_BIN) $(CLIENT_BIN)
