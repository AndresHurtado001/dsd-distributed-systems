# Makefile para la calculadora RPC
# Variables
CC = gcc
CFLAGS = -I/usr/include/tirpc
LDFLAGS = -ltirpc
RM = rm -f

# Archivos generados por rpcgen
RPCGEN_FILES = calculadora.h calculadora_clnt.c calculadora_svc.c calculadora_xdr.c

# Archivos del cliente
CLIENT_OBJS = calculadora.o calculadora_clnt.o calculadora_xdr.o
CLIENT_TARGET = calculadora_client

# Archivos del servidor
SERVER_OBJS = calculadora_proc.o calculadora_svc.o calculadora_xdr.o
SERVER_TARGET = calculadora_server

# Regla predeterminada
all: rpcgen $(CLIENT_TARGET) $(SERVER_TARGET)

# Objetivo explícito para generar archivos con rpcgen
rpcgen: calculadora.x
	rpcgen -C calculadora.x

# Compilar el cliente
$(CLIENT_TARGET): $(CLIENT_OBJS)
	$(CC) -o $@ $(CLIENT_OBJS) $(LDFLAGS)

# Compilar el servidor
$(SERVER_TARGET): $(SERVER_OBJS)
	$(CC) -o $@ $(SERVER_OBJS) $(LDFLAGS)

# Regla para compilar archivos objeto
%.o: %.c
	$(CC) $(CFLAGS) -c $< -o $@

# Dependencias de archivos
calculadora.o: calculadora.c calculadora.h
calculadora_clnt.o: calculadora_clnt.c calculadora.h
calculadora_svc.o: calculadora_svc.c calculadora.h
calculadora_proc.o: calculadora_proc.c calculadora.h
calculadora_xdr.o: calculadora_xdr.c calculadora.h

# Limpiar archivos generados
clean:
	$(RM) *.o $(CLIENT_TARGET) $(SERVER_TARGET) $(RPCGEN_FILES)
	
# Limpiar solo archivos objeto y ejecutables manteniendo archivos generados
cleanobj:
	$(RM) *.o $(CLIENT_TARGET) $(SERVER_TARGET)

# Ejecutar solo rpcgen
genrpc: calculadora.x
	rpcgen -C calculadora.x

.PHONY: all clean cleanobj rpcgen genrpc