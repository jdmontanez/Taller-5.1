package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.util.ArrayList;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uniandes.dpoo.hamburguesas.mundo.Ingrediente;
import uniandes.dpoo.hamburguesas.mundo.ProductoAjustado;
import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;

public class ProductoAjustadoTest
{
	private ProductoMenu productoBase;

	private ProductoAjustado productoAjustado1;

	private Ingrediente ingrediente1;

	private Ingrediente ingrediente2;

	@BeforeEach
	void setUp( ) throws Exception
	{
		productoBase = new ProductoMenu( "corral", 10000 );
		productoAjustado1 = new ProductoAjustado( productoBase );

		ingrediente1 = new Ingrediente( "tomate", 1000 );
		ingrediente2 = new Ingrediente( "lechuga", 500 );
	}

	@AfterEach
	void tearDown( ) throws Exception
	{
	}

	@Test
	void testGetNombre( )
	{
		assertEquals( "corral", productoAjustado1.getNombre( ), "El nombre del producto ajustado no es el esperado." );
	}

	@Test
	void testGetPrecioSinAjustes( )
	{
		assertEquals( 10000, productoAjustado1.getPrecio( ), "El precio del producto ajustado sin modificaciones no es el esperado." );
	}

	@Test
	void testGetPrecioConIngredientesAgregados( ) throws Exception
	{
		agregarIngredienteAlCampoInterno( "agregados", ingrediente1 );
		agregarIngredienteAlCampoInterno( "agregados", ingrediente2 );

		assertEquals( 11500, productoAjustado1.getPrecio( ), "El precio del producto ajustado con ingredientes agregados no es el esperado." );
	}

	@Test
	void testGenerarTextoFactura( ) throws Exception
	{
		agregarIngredienteAlCampoInterno( "agregados", ingrediente1 );
		agregarIngredienteAlCampoInterno( "eliminados", ingrediente2 );

		String textoFactura = productoAjustado1.generarTextoFactura( );
		assertTrue( textoFactura.contains( "+tomate" ), "La factura del producto ajustado debe mostrar el ingrediente agregado." );
		assertTrue( textoFactura.contains( "-lechuga" ), "La factura del producto ajustado debe mostrar el ingrediente eliminado." );
		assertTrue( textoFactura.trim( ).endsWith( "11000" ), "El precio final del producto ajustado no es el esperado." );
	}

	@SuppressWarnings( "unchecked" )
	private void agregarIngredienteAlCampoInterno( String nombreCampo, Ingrediente ingrediente ) throws Exception
	{
		Field campo = ProductoAjustado.class.getDeclaredField( nombreCampo );
		campo.setAccessible( true );
		ArrayList<Ingrediente> ingredientes = ( ArrayList<Ingrediente> ) campo.get( productoAjustado1 );
		ingredientes.add( ingrediente );
	}

}
