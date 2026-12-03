GEN_DIR = gen-py
THRIFT_FILE = calculadora.thrift

all: thrift copy

thrift:
	thrift -gen py $(THRIFT_FILE)

copy:
	cp servidor.py cliente.py $(GEN_DIR)/

clean:
	rm -rf $(GEN_DIR)
