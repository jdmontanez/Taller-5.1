package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.nio.file.Files;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uniandes.dpoo.hamburguesas.excepciones.NoHayPedidoEnCursoException;
import uniandes.dpoo.hamburguesas.excepciones.ProductoFaltanteException;
import uniandes.dpoo.hamburguesas.excepciones.ProductoRepetidoException;
import uniandes.dpoo.hamburguesas.excepciones.YaHayUnPedidoEnCursoException;
import uniandes.dpoo.hamburguesas.mundo.Pedido;
import uniandes.dpoo.hamburguesas.mundo.Restaurante;

public class RestauranteTest
{
	private Restaurante restaurante1;

	private File archivoFacturaGenerada;

	@BeforeEach
	void setUp( ) throws Exception
	{
		restaurante1 = new Restaurante( );
		new File( "facturas" ).mkdirs( );
	}

	@AfterEach
	void tearDown( ) throws Exception
	{
		if( archivoFacturaGenerada != null && archivoFacturaGenerada.exists( ) )
		{
			archivoFacturaGenerada.delete( );
		}
	}

	@Test
	void testConstructor( )
	{
		assertNull( restaurante1.getPedidoEnCurso( ), "No debe haber un pedido en curso al crear el restaurante." );
		assertEquals( 0, restaurante1.getPedidos( ).size( ), "La lista de pedidos debe iniciar vacía." );
		assertEquals( 0, restaurante1.getIngredientes( ).size( ), "La lista de ingredientes debe iniciar vacía." );
		assertEquals( 0, restaurante1.getMenuBase( ).size( ), "La lista del menú base debe iniciar vacía." );
		assertEquals( 0, restaurante1.getMenuCombos( ).size( ), "La lista de combos debe iniciar vacía." );
	}

	@Test
	void testIniciarPedido( ) throws Exception
	{
		restaurante1.iniciarPedido( "Juan Perez", "Calle 1" );

		assertNotNull( restaurante1.getPedidoEnCurso( ), "Debe existir un pedido en curso luego de iniciarlo." );
		assertEquals( "Juan Perez", restaurante1.getPedidoEnCurso( ).getNombreCliente( ), "El cliente del pedido en curso no es el esperado." );
	}

	@Test
	void testIniciarPedidoConPedidoExistente( ) throws Exception
	{
		restaurante1.iniciarPedido( "Juan Perez", "Calle 1" );

		YaHayUnPedidoEnCursoException excepcion = assertThrows( YaHayUnPedidoEnCursoException.class, () -> restaurante1.iniciarPedido( "Maria Perez", "Calle 2" ) );
		assertTrue( excepcion.getMessage( ).contains( "Juan Perez" ), "El mensaje debe incluir el cliente del pedido existente." );
	}

	@Test
	void testCerrarPedidoSinPedidoEnCurso( )
	{
		assertThrows( NoHayPedidoEnCursoException.class, () -> restaurante1.cerrarYGuardarPedido( ) );
	}

	@Test
	void testCerrarYGuardarPedido( ) throws Exception
	{
		restaurante1.iniciarPedido( "Juan Perez", "Calle 1" );
		Pedido pedidoEnCurso = restaurante1.getPedidoEnCurso( );
		int idPedido = pedidoEnCurso.getIdPedido( );

		restaurante1.cerrarYGuardarPedido( );

		archivoFacturaGenerada = new File( "facturas/factura_" + idPedido + ".txt" );
		String textoEsperado = "Cliente: Juan Perez\n"
				+ "Dirección: Calle 1\n"
				+ "----------------\n"
				+ "----------------\n"
				+ "Precio Neto:  0\n"
				+ "IVA:          0\n"
				+ "Precio Total: 0\n";

		assertNull( restaurante1.getPedidoEnCurso( ), "Después de cerrar el pedido no debe quedar uno en curso." );
		assertTrue( archivoFacturaGenerada.exists( ), "La factura del pedido no fue creada." );
		assertEquals( textoEsperado, Files.readString( archivoFacturaGenerada.toPath( ) ), "La factura guardada no coincide con el texto esperado." );
	}

	@Test
	void testCargarInformacionRestaurante( ) throws Exception
	{
		File archivoIngredientes = new File( "data/ingredientes.txt" );
		File archivoMenu = new File( "data/menu.txt" );
		File archivoCombos = new File( "data/combos.txt" );

		restaurante1.cargarInformacionRestaurante( archivoIngredientes, archivoMenu, archivoCombos );

		assertEquals( 15, restaurante1.getIngredientes( ).size( ), "La cantidad de ingredientes cargados no es la esperada." );
		assertEquals( 22, restaurante1.getMenuBase( ).size( ), "La cantidad de productos base cargados no es la esperada." );
		assertEquals( 4, restaurante1.getMenuCombos( ).size( ), "La cantidad de combos cargados no es la esperada." );
		assertEquals( "lechuga", restaurante1.getIngredientes( ).get( 0 ).getNombre( ), "El primer ingrediente cargado no es el esperado." );
		assertEquals( "corral", restaurante1.getMenuBase( ).get( 0 ).getNombre( ), "El primer producto base cargado no es el esperado." );
		assertEquals( "combo corral", restaurante1.getMenuCombos( ).get( 0 ).getNombre( ), "El primer combo cargado no es el esperado." );
	}

	@Test
	void testCargarInformacionConIngredienteRepetido( ) throws Exception
	{
		File archivoIngredientes = File.createTempFile( "ingredientes-repetidos", ".txt" );
		File archivoMenu = File.createTempFile( "menu-vacio", ".txt" );
		File archivoCombos = File.createTempFile( "combos-vacio", ".txt" );

		Files.writeString( archivoIngredientes.toPath( ), "tomate;1000\ntomate;2000\n" );

		assertThrows( ProductoRepetidoException.class, () -> restaurante1.cargarInformacionRestaurante( archivoIngredientes, archivoMenu, archivoCombos ) );

		archivoIngredientes.delete( );
		archivoMenu.delete( );
		archivoCombos.delete( );
	}

	@Test
	void testCargarInformacionConProductoFaltanteEnCombo( ) throws Exception
	{
		File archivoIngredientes = File.createTempFile( "ingredientes", ".txt" );
		File archivoMenu = File.createTempFile( "menu", ".txt" );
		File archivoCombos = File.createTempFile( "combos-faltante", ".txt" );

		Files.writeString( archivoIngredientes.toPath( ), "tomate;1000\n" );
		Files.writeString( archivoMenu.toPath( ), "corral;14000\n" );
		Files.writeString( archivoCombos.toPath( ), "combo prueba;10%;corral;papas medianas\n" );

		assertThrows( ProductoFaltanteException.class, () -> restaurante1.cargarInformacionRestaurante( archivoIngredientes, archivoMenu, archivoCombos ) );

		archivoIngredientes.delete( );
		archivoMenu.delete( );
		archivoCombos.delete( );
	}

}
