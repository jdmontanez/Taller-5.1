package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;

public class ProductoMenuTest
{
	private ProductoMenu producto1;

	@BeforeEach
	void setUp( ) throws Exception
	{
		producto1 = new ProductoMenu( "corral", 10000 );
	}

	@AfterEach
	void tearDown( ) throws Exception
	{
	}

	@Test
	void testGetNombre( )
	{
		assertEquals( "corral", producto1.getNombre( ), "El nombre del producto no es el esperado." );
	}

	@Test
	void testGetPrecio( )
	{
		assertEquals( 10000, producto1.getPrecio( ), "El precio del producto no es el esperado." );
	}

	@Test
	void testGenerarTextoFactura( )
	{
		String textoEsperado = "corral\n            10000\n";
		assertEquals( textoEsperado, producto1.generarTextoFactura( ), "El texto de factura no es el esperado." );
	}

}
