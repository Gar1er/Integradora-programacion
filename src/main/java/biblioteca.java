import java.time.LocalDate;
import java.util.Scanner;

public class biblioteca {
    static Scanner teclado = new Scanner(System.in);

    // Días que se pueden tener el libro sin pagar y costo por cada día extra
    static final int DIAS_GRATIS = 14;
    static final double COSTO_POR_DIA = 5.0;

    public static void main(String[] args) {
        final String USUARIOCORRECTO = "bibliotecario";
        final String CONTRASENACORRECTA = "biblioteca123";
        String usuario;
        String constrasena;
        String clave;
        String lector;
        boolean accesoCorrecto = false;
        boolean salir = false;
        int opcion;
        int opcionRegistro;
        int opcionPrestamo;
        int opcionDevolucion;
        int cantidadLibros;
        int totalLIbros = 0;

        String [][] libros = null;
        String [] datos = {"clave", "nombre", "cantidad", "autor", "genero"};
        // Cada préstamo guarda: 0 clave, 1 titulo, 2 autor, 3 lector,
        String [][] prestamos = new String[50][8];

        for (int i = 0; i < 3;){
            System.out.print("Ingresa el usuario : ");
            usuario = teclado.nextLine();
            System.out.print("Ingresa la contraseña : ");
            constrasena = teclado.nextLine();

            if (validarAcceso(usuario,constrasena, USUARIOCORRECTO, CONTRASENACORRECTA)){
                System.out.println("Acceso concedido");
                accesoCorrecto = true;
                break;
            } else {
                System.err.println("El usuario o contraseña no coinciden");
                System.out.println("Intento "+(i+1)+" de 3");
                i++;
            }
        }

        if (!accesoCorrecto){
            System.err.println("Acceso bloqueado");
            teclado.close();
            return;
        }

        do {
            mostrarMenu();
            opcion = teclado.nextInt();
            teclado.nextLine();

            switch (opcion){
                case 1:
                    System.out.println("==CATALOGO DE LIBROS===");
                    mostrarCatlogo(libros,datos);
                    break;
                case 2:
                    System.out.println("===BUSQUEDA===");
                    System.out.println("Ingresa la clave del libro");
                    clave = teclado.nextLine();
                    buscarLibro(libros,datos,clave);
                    break;
                case 3:
                    System.out.println("===REGISTRO DE LIBROS===");
                    System.out.println("1.- Registra un libro");
                    System.out.println("2.- Editar cantidad");
                    opcionRegistro = teclado.nextInt();
                    switch (opcionRegistro){
                        case 1:
                            System.out.print("¿Cuantos libros quieres registar?");
                            cantidadLibros = teclado.nextInt();
                            teclado.nextLine();
                            if (cantidadLibros <= 0){
                                System.out.print("Debes registrar al menos un libro");
                                break;
                            }

                            if (libros == null){
                                libros = new String[cantidadLibros][5];
                            } else {
                                String [][] matrizTemporal = new String[totalLIbros + cantidadLibros][5];
                                for (int i = 0; i < totalLIbros; i++){
                                    for (int j = 0; j < 5; j++){
                                        matrizTemporal[i][j] = libros[i][j];
                                    }
                                }
                                libros = matrizTemporal;
                            }
                            registarLibros(libros,datos, totalLIbros);
                            totalLIbros += cantidadLibros;
                            break;
                        case 2:
                            System.out.print("Ingresa la clave del libro que quieras editar su cantidad");
                            teclado.nextLine();
                            clave = teclado.nextLine();
                            editarCantidadLibros(libros, datos, clave);
                            break;
                    }
                    break;
                case 4:
                    System.out.println("===PRESTAMOS===");
                    System.out.println("1.- Registrar un prestamo");
                    System.out.println("2.- Ficha de libros en prestamo");
                    opcionPrestamo = teclado.nextInt();
                    teclado.nextLine();
                    switch (opcionPrestamo){
                        case 1:
                            hacerPrestamo(libros, prestamos, datos);
                            break;
                        case 2:
                            mostrarFichaPrestamos(prestamos);
                            break;
                        default:
                            System.out.println("Opción invalida");
                            break;
                    }
                    break;
                case 5:
                    System.out.println("===DEVOLUCIONES===");
                    System.out.println("1.- Registrar una devolucion (ticket)");
                    System.out.println("2.- Estadisticas de prestamos");
                    opcionDevolucion = teclado.nextInt();
                    teclado.nextLine();
                    switch (opcionDevolucion){
                        case 1:
                            devolverLibro(libros, prestamos);
                            break;
                        case 2:
                            mostrarEstadisticas(libros, prestamos);
                            break;
                        default:
                            System.out.println("Opción invalida");
                            break;
                    }
                    break;
                case 6:
                    System.out.println("===SALIR===");
                    System.out.println("¿Estas seguro de que quieres salir? s/n");
                    String respuesta = teclado.nextLine();
                    if (respuesta.equalsIgnoreCase("s")){
                        System.out.println("Saliendo...");
                        salir = true;
                        break;
                    } else {
                        System.err.println("Se canceló");
                    }
                    break;
                default:
                    System.out.println("Opción invalida");
                    break;
            }
        }while (!salir);


    }




    //Verificación de acceso
    public static boolean validarAcceso(String usuario, String contrasena, String usuarioCorrecto, String contrasenaCorrecta){
        return usuarioCorrecto.equals(usuario) && contrasenaCorrecta.equals(contrasena);
    }

    //Mostrar menú
    public static void mostrarMenu(){
        System.out.println("---Menu---");
        System.out.println("1.- Catalogo");
        System.out.println("2.- Busqueda de libros");
        System.out.println("3.- Registro de libros");
        System.out.println("4.- Prestamos");
        System.out.println("5.- Devoluciones");
        System.out.println("6.- Salir");
    }

    //Registro de libros
    public static void registarLibros(String[][] matriz, String[] datos, int filaInicio){
        for (int fila = filaInicio;fila< matriz.length;fila++){
            System.out.println("Registro del libro #"+(fila+1));
            for (int columna = 0; columna < matriz[fila].length;columna++){
                if (columna == 0){
                    boolean claveRepetida;
                    String claveIngresada;

                    do {
                        claveRepetida = true;
                        System.out.print("Ingresa "+datos[columna]+": ");
                        claveIngresada = teclado.nextLine();

                        if (!claveIngresada.matches("\\d{1,5}")){
                            System.err.println("Error: la clave solo puede tener de 1 a 5 digitos");
                            claveRepetida = false;
                        } else {
                            for (int i = 0; i < fila; i++){
                                if (matriz[i][0].equalsIgnoreCase(claveIngresada)){
                                    System.err.println("Error: la clave ya existe");
                                    claveRepetida = false;
                                    break;
                                }
                            }
                        }
                    } while (!claveRepetida);

                    matriz[fila][0] = claveIngresada;
                } else if (columna == 2) {
                    int unidades = 0;
                    boolean cantidadValida;
                    do {
                        cantidadValida = true;
                        System.out.print("Ingresa "+datos[columna]+" (máximo 20 unidades) : ");
                        String entrada = teclado.nextLine().trim();

                        if (!entrada.matches("\\d{1,5}")){
                            System.err.println("Error: debes ingresar solo números");
                            cantidadValida = false;
                        } else {
                            unidades = Integer.parseInt(entrada);
                            if (unidades <= 0 || unidades > 20){
                                System.err.println("Error: la cantidad deber ser entre 1 y 20");
                                cantidadValida = false;
                            }
                        }
                    } while (!cantidadValida);

                    matriz[fila][2] = String.valueOf(unidades);
                } else {
                    System.out.print("Ingresa "+datos[columna]+": ");
                    matriz[fila][columna] = teclado.nextLine();
                }
            }
        }
    }

    //Mostrar libros
    public static void mostrarCatlogo(String[][] matriz, String[] datos){
        if (matriz == null){
            System.out.println("Aún no hay libros registrados");
            return;
        }
        for (int fila = 0; fila< matriz.length;fila++){
            System.out.println("==============");
            for (int columna = 0; columna < matriz[fila].length;columna++){
                System.out.println(datos[columna]+": "+matriz[fila][columna]);
            }
        }
    }

    //Editar la cantidad de los libros
    public static void editarCantidadLibros(String[][] matriz, String[] datos, String clave){
        if (matriz == null){
            System.err.println("Aún no hay liros ingresados");
            return;
        }

        boolean encontrado = false;

        for (int fila = 0; fila < matriz.length; fila++){
            if (matriz[fila][0].equalsIgnoreCase(clave)){
                encontrado = true;
                System.out.println("Libro encntrado: "+matriz[fila][1]);
                System.out.println("Cantidad actual: "+matriz[fila][2]);

                int nuevaCantidad;
                do {
                    System.out.print("Ingresa la nueva cantidad de unidades : ");
                    nuevaCantidad = teclado.nextInt();
                } while (nuevaCantidad <= 0 || nuevaCantidad > 20);

                matriz[fila][2] = String.valueOf(nuevaCantidad);
                System.out.println("Cantidad actualizada correctamente");
                break;
            }
        }

        if (!encontrado){
            System.err.println("No se encontro ningún libro con esa clave");
        }

    }

    //Buscar libro con su clave
    public static void buscarLibro(String[][] matriz, String[] datos, String clave){
        if (matriz == null){
            System.err.println("Aun no hay libros registrados");
            return;
        }

        boolean encontrado = false;

        for (int fila = 0; fila<matriz.length; fila++){
            if (matriz[fila][0].equalsIgnoreCase(clave)){
                encontrado = true;
                System.out.println("Libro encoontrado con exito");
                System.out.println("Nombre: "+matriz[fila][1]);
                System.out.println("Disponibles: "+matriz[fila][2]);
            }
        }

        if (!encontrado){
            System.err.println("No se encontro ni un libro con esa clave");
        }
    }

    //Pedir una fecha
    public static LocalDate leerFecha(String mensaje){
        while (true){
            System.out.print(mensaje);
            String entrada = teclado.nextLine().trim();
            if (entrada.isEmpty()){
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(entrada);
            } catch (Exception e){
                System.err.println("Error: usa el formato (ejemplo 2026-12-10)");
            }
        }
    }

    //Buscar un lugar libre en la lista de espera
    public static int buscarEspacioPrestamo(String[][] prestamos){
        for (int i = 0; i < prestamos.length; i++){
            if (prestamos[i][0] == null){
                return i;
            }
        }
        return -1;
    }

    //Realizar prestamo
    public static void hacerPrestamo(String[][] matriz, String[][] prestamos, String[] datos) {
        if (matriz == null) {
            System.err.println("Aun no hay libros registrados");
            return;
        }

        int espacio = buscarEspacioPrestamo(prestamos);
        if (espacio == -1) {
            System.err.println("Ya no hay espacio para registrar mas prestamos");
            return;
        }

        System.out.print("Ingresa la clave del libro a prestar: ");
        String clave = teclado.nextLine();
        System.out.print("Ingresa el nombre del lector: ");
        String nombreLector = teclado.nextLine();
        boolean encontrado = false;
        for (int fila = 0; fila < matriz.length; fila++) {
            if (matriz[fila][0].equalsIgnoreCase(clave)) {
                encontrado = true;
                System.out.println("Busqueda de clave con exito");
                for (int columna = 0; columna < matriz[fila].length; columna++) {
                    System.out.println(datos[columna] + ": " + matriz[fila][columna]);
                }
                int copiasDisponibles = Integer.parseInt(matriz[fila][2]);
                if (copiasDisponibles <= 0) {
                    System.err.println("No hay copias disponibles");
                } else {
                    LocalDate fechaPrestamo = leerFecha("Fecha del prestamo (aaaa-mm-dd, Enter = hoy): ");

                    copiasDisponibles = copiasDisponibles - 1;
                    matriz[fila][2] = "" + copiasDisponibles;

                    prestamos[espacio][0] = matriz[fila][0];
                    prestamos[espacio][1] = matriz[fila][1];
                    prestamos[espacio][2] = matriz[fila][3];
                    prestamos[espacio][3] = nombreLector;
                    prestamos[espacio][4] = fechaPrestamo.toString();
                    prestamos[espacio][5] = "ACTIVO";
                    prestamos[espacio][6] = "";
                    prestamos[espacio][7] = "0";

                    System.out.println("===============\nPrestamo registrado con exito a: " + nombreLector+"\n===============");
                    System.out.println("Libro: " + matriz[fila][1] + " (" + matriz[fila][3] + ")");
                    System.out.println("Fecha de prestamo: " + fechaPrestamo);
                    System.out.println("Fecha limite sin cargo: " + fechaPrestamo.plusDays(DIAS_GRATIS));
                    System.out.println("Disponibles: " + matriz[fila][2]);
                }
                break;
            }
        }
        if (!encontrado) {
            System.err.println("No se encontro ningun libro con esa clave");
        }
    }

    //Ficha de los libros que estan en prestamo
    public static void mostrarFichaPrestamos(String[][] prestamos){
        LocalDate hoy = LocalDate.now();
        boolean hayActivos = false;

        System.out.println("===== FICHA DE LIBROS EN PRESTAMO =====");
        for (int i = 0; i < prestamos.length; i++){
            if (prestamos[i][0] != null && prestamos[i][5].equals("ACTIVO")){
                hayActivos = true;
                LocalDate desde = LocalDate.parse(prestamos[i][4]);
                long dias = hoy.toEpochDay() - desde.toEpochDay();

                System.out.println("---------------------------------------");
                System.out.println("Clave: " + prestamos[i][0]);
                System.out.println("Libro: " + prestamos[i][1]);
                System.out.println("Autor: " + prestamos[i][2]);
                System.out.println("Lector: " + prestamos[i][3]);
                System.out.println("En prestamo desde: " + desde);
                System.out.println("Dias transcurridos: " + dias);
                if (dias > DIAS_GRATIS){
                    System.out.println("Estado: CON RETRASO de " + (dias - DIAS_GRATIS) + " dia(s)");
                } else {
                    System.out.println("Estado: en tiempo (le quedan " + (DIAS_GRATIS - dias) + " dia(s) sin cargo)");
                }
            }
        }

        if (!hayActivos){
            System.out.println("No hay libros en prestamo por el momento");
        } else {
            System.out.println("---------------------------------------");
        }
    }

    //Registrar devolucion y generar ticket
    public static void devolverLibro(String[][] matriz, String[][] prestamos){
        if (matriz == null){
            System.err.println("Aun no hay libros registrados");
            return;
        }

        System.out.print("Ingresa la clave del libro a devolver: ");
        String clave = teclado.nextLine();
        System.out.print("Ingresa el nombre del lector: ");
        String nombreLector = teclado.nextLine();

        int indice = -1;
        for (int i = 0; i < prestamos.length; i++){
            if (prestamos[i][0] != null
                    && prestamos[i][0].equalsIgnoreCase(clave)
                    && prestamos[i][3].equalsIgnoreCase(nombreLector)
                    && prestamos[i][5].equals("ACTIVO")){
                indice = i;
                break;
            }
        }

        if (indice == -1){
            System.err.println("No hay un prestamo activo de ese libro para ese lector");
            return;
        }

        LocalDate fechaPrestamo = LocalDate.parse(prestamos[indice][4]);
        LocalDate fechaDevolucion;
        do {
            fechaDevolucion = leerFecha("Fecha de devolucion (aaaa-mm-dd, Enter = hoy): ");
            if (fechaDevolucion.isBefore(fechaPrestamo)){
                System.err.println("Error: la devolucion no puede ser antes del prestamo");
            }
        } while (fechaDevolucion.isBefore(fechaPrestamo));

        long dias = fechaDevolucion.toEpochDay() - fechaPrestamo.toEpochDay();
        long diasRetraso = 0;
        double cobro = 0;
        if (dias > DIAS_GRATIS){
            diasRetraso = dias - DIAS_GRATIS;
            cobro = diasRetraso * COSTO_POR_DIA;
        }

        prestamos[indice][5] = "DEVUELTO";
        prestamos[indice][6] = fechaDevolucion.toString();
        prestamos[indice][7] = "" + cobro;

        // El libro vuelve al inventario
        for (int fila = 0; fila < matriz.length; fila++){
            if (matriz[fila][0].equalsIgnoreCase(clave)){
                int copias = Integer.parseInt(matriz[fila][2]) + 1;
                matriz[fila][2] = "" + copias;
                break;
            }
        }

        System.out.println("=========== TICKET DE DEVOLUCION ===========");
        System.out.println("Ticket No.: " + (indice + 1));
        System.out.println("Lector: " + prestamos[indice][3]);
        System.out.println("Libro: " + prestamos[indice][1]);
        System.out.println("Autor: " + prestamos[indice][2]);
        System.out.println("Fecha de prestamo: " + fechaPrestamo);
        System.out.println("Fecha de devolucion: " + fechaDevolucion);
        System.out.println("Dias en prestamo: " + dias);
        System.out.println("Dias sin cargo: " + DIAS_GRATIS);
        if (diasRetraso > 0){
            System.out.println("Dias de retraso: " + diasRetraso);
            System.out.println("Costo por dia: $" + COSTO_POR_DIA);
            System.out.println("TOTAL A PAGAR: $" + cobro);
        } else {
            System.out.println("Devuelto a tiempo, no hay cobro");
            System.out.println("TOTAL A PAGAR: $0.00");
        }
        System.out.println("============================================");
    }

    //Estadisticas de prestamos
    public static void mostrarEstadisticas(String[][] matriz, String[][] prestamos){
        int total = 0;
        int activos = 0;
        int devueltos = 0;
        double totalCobrado = 0;

        for (int i = 0; i < prestamos.length; i++){
            if (prestamos[i][0] != null){
                total++;
                if (prestamos[i][5].equals("ACTIVO")){
                    activos++;
                } else {
                    devueltos++;
                    totalCobrado += Double.parseDouble(prestamos[i][7]);
                }
            }
        }

        if (total == 0){
            System.out.println("Aun no hay prestamos registrados");
            return;
        }

        System.out.println("========== ESTADISTICAS ==========");
        System.out.println("Prestamos realizados: " + total);
        System.out.println("Libros en prestamo ahora: " + activos);
        System.out.println("Libros devueltos: " + devueltos);
        System.out.println("Total cobrado por retrasos: $" + totalCobrado);

        System.out.println("--- Prestamos por libro ---");
        int maximo = 0;
        int indiceMasPrestado = -1;
        for (int fila = 0; fila < matriz.length; fila++){
            int veces = 0;
            for (int i = 0; i < prestamos.length; i++){
                if (prestamos[i][0] != null && prestamos[i][0].equalsIgnoreCase(matriz[fila][0])){
                    veces++;
                }
            }
            if (veces > 0){
                System.out.println("Clave " + matriz[fila][0] + " | " + matriz[fila][1]
                        + " | Autor: " + matriz[fila][3] + " | Veces prestado: " + veces);
                if (veces > maximo){
                    maximo = veces;
                    indiceMasPrestado = fila;
                }
            }
        }

        if (indiceMasPrestado != -1){
            System.out.println("--- Libro mas prestado ---");
            System.out.println(matriz[indiceMasPrestado][1] + " (Autor: " + matriz[indiceMasPrestado][3]
                    + ") con " + maximo + " prestamo(s)");
        }
        System.out.println("==================================");
    }

}