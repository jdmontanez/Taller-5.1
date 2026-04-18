package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uniandes.dpoo.hamburguesas.mundo.Combo;
import uniandes.dpoo.hamburguesas.mundo.Pedido;
import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;

public class PedidoTest
{
	private Pedido pedido1;

	private ProductoMenu producto1;

	private ProductoMenu producto2;

	private Combo combo1;

	private File archivoTemporal;

	@BeforeEach
	void setUp( ) throws Exception
	{
		pedido1 = new Pedido( "Juan Perez", "Calle 1" );

		producto1 = new ProductoMenu( "corral", 1000 );
		producto2 = new ProductoMenu( "papas", 2000 );

		ArrayList<ProductoMenu> itemsCombo = new ArrayList<>( );
		itemsCombo.add( producto1 );
		itemsCombo.add( producto2 );
		combo1 = new Combo( "almuerzo", 0.2, itemsCombo );

		archivoTemporal = File.createTempFile( "factura-pedido", ".txt" );
	}

	@AfterEach
	void tearDown( ) throws Exception
	{
		if( archivoTemporal != null && archivoTemporal.exists( ) )
		{
			archivoTemporal.delete( );
		}
	}

	@Test
	void testGetIdPedido( )
	{
		Pedido pedido2 = new Pedido( "Maria Perez", "Calle 2" );

		assertEquals( pedido1.getIdPedido( ) + 1, pedido2.getIdPedido( ), "El id del pedido no incrementa como se espera." );
	}

	@Test
	void testGetNombreCliente( )
	{
		assertEquals( "Juan Perez", pedido1.getNombreCliente( ), "El nombre del cliente no es el esperado." );
	}

	@Test
	void testAgregarProductoYGetPrecioTotalPedido( )
	{
		cargarEscenarioFactura( );

		assertEquals( 1904, pedido1.getPrecioTotalPedido( ), "El precio total del pedido no es el esperado." );
	}

	@Test
	void testGenerarTextoFactura( )
	{
		cargarEscenarioFactura( );

		String textoEsperado = "Cliente: Juan Perez\n"
				+ "Dirección: Calle 1\n"
				+ "----------------\n"
				+ "corral\n"
				+ "            1000\n"
				+ "Combo almuerzo\n"
				+ " Descuento: 0.2\n"
				+ "            600\n"
				+ "----------------\n"
				+ "Precio Neto:  1600\n"
				+ "IVA:          304\n"
				+ "Precio Total: 1904\n";

		assertEquals( textoEsperado, pedido1.generarTextoFactura( ), "El texto de la factura no es el esperado." );
	}

	@Test
	void testGuardarFactura( ) throws Exception
	{
		cargarEscenarioFactura( );

		pedido1.guardarFactura( archivoTemporal );

		assertTrue( archivoTemporal.exists( ), "El archivo de factura no fue creado." );
		assertEquals( pedido1.generarTextoFactura( ), Files.readString( archivoTemporal.toPath( ) ), "La factura guardada no coincide con el texto generado." );
	}

	private void cargarEscenarioFactura( )
	{
		pedido1.agregarProducto( producto1 );
		pedido1.agregarProducto( combo1 );
	}
}
