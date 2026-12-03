/* 
Archivo calculadora.x:
*/

#define MAX_VECTOR 10

enum operador{
	SUMA = 0,
	RESTA = 1,
	MULTIPLICA = 2,
	DIVIDE = 3,
    MODULO = 4,
    POTENCIA = 5
};

struct operacion{
    int num1;
    int num2;
    enum operador op;
};

struct mi_vector {
    int elementos [MAX_VECTOR];
    int longitud;
};

struct vectores {
    struct mi_vector v1;
    struct mi_vector v2;
};

program CALC_PROG{
    version CALC_VER{
        int calculo(operacion) = 1;
        struct mi_vector suma_vectores(struct vectores) = 2;
    } = 1;
} = 0x20000001;


