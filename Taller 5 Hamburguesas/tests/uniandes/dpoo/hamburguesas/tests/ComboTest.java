package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uniandes.dpoo.hamburguesas.mundo.Combo;
import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;

public class ComboTest
{
	private Combo combo1;

	@BeforeEach
	void setUp( ) throws Exception
	{
		ArrayList<ProductoMenu> itemsCombo = new ArrayList<>( );
		itemsCombo.add( new ProductoMenu( "corral", 1000 ) );
		itemsCombo.add( new ProductoMenu( "papas", 2000 ) );

		combo1 = new Combo( "almuerzo", 0.2, itemsCombo );
	}

	@AfterEach
	void tearDown( ) throws Exception
	{
	}

	@Test
	void testGetNombre( )
	{
		assertEquals( "almuerzo", combo1.getNombre( ), "El nombre del combo no es el esperado." );
	}

	@Test
	void testGetPrecio( )
	{
		assertEquals( 600, combo1.getPrecio( ), "El precio del combo no es el esperado." );
	}

	@Test
	void testGenerarTextoFactura( )
	{
		String textoEsperado = "Combo almuerzo\n Descuento: 0.2\n            600\n";
		assertEquals( textoEsperado, combo1.generarTextoFactura( ), "El texto de factura no es el esperado." );
	}
}