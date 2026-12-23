/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2021 Peter S. Heijnen
 *
 * This library is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 2.1 of the License, or (at your option) any later version.
 *
 * This library is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this library; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
 */

package ab.j3d;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

import static java.util.Arrays.*;
import static java.util.Collections.*;
import org.jspecify.annotations.*;

/**
 * Unit test or {@link HashList}.
 *
 * @author Gerrit Meinders
 */
@SuppressWarnings( { "InstanceVariableMayNotBeInitialized", "JavaDoc" } )
class TestHashList
{
	private @Nullable HashList<String> list;

	@BeforeEach
	void setUp()
	{
		list = new HashList<>();
	}

	@SuppressWarnings( "ConstantConditions" )
	@AfterEach
	void tearDown()
	{
		list = null;
	}

	@Test
	void testCopyConstructor()
	{
		var list = new HashList<String>( asList( "a", "b", "c" ) );
		assertEquals( asList( "a", "b", "c" ), list, "Unexpected elements." );
	}

	@Test
	void testAdd()
	{
		List<String> list = this.list;
		list.add( "a" );
		list.add( "b" );
		list.add( 1, "c" );
		list.add( 2, "a" );
		assertEquals( asList( "a", "c", "a", "b" ), list, "Unexpected elements." );
		assertThrows( NullPointerException.class, () -> list.add( null ) );
	}

	@Test
	void testAddAll()
	{
		List<String> list = this.list;
		list.add( "a" );
		list.add( "b" );
		list.addAll( asList( "b", "c" ) );
		assertEquals( asList( "a", "b", "b", "c" ), list, "Unexpected elements." );

		list.addAll( 3, asList( "c", "b", "a" ) );
		assertEquals( asList( "a", "b", "b", "c", "b", "a", "c" ), list, "Unexpected elements." );
	}

	@Test
	void testClear()
	{
		List<String> list = this.list;
		list.add( "a" );
		list.add( "b" );
		list.add( "c" );
		list.clear();
		assertEquals( emptyList(), list, "Unexpected elements." );
	}

	@Test
	void testContains()
	{
		List<String> list = this.list;
		list.add( "a" );
		list.add( "b" );
		list.add( "c" );
		assertTrue( list.contains( "a" ), "Unexpected result." );
		assertTrue( list.contains( "b" ), "Unexpected result." );
		assertTrue( list.contains( "c" ), "Unexpected result." );
		assertFalse( list.contains( "d" ), "Unexpected result." );
		assertFalse( list.contains( null ), "Unexpected result." );
	}

	@Test
	void testContainsAll()
	{
		List<String> list = this.list;
		list.add( "a" );
		list.add( "b" );
		list.add( "c" );
		assertTrue( list.containsAll( asList( "c", "b", "a" ) ), "Unexpected result." );
		assertTrue( list.containsAll( asList( "a", "c", "c" ) ), "Unexpected result." );
		assertFalse( list.containsAll( asList( "a", "c", "d" ) ), "Unexpected result." );
	}

	@Test
	void testIndexOf()
	{
		List<String> list = this.list;

		list.add( "a" );
		assertEquals( 0, list.indexOf( "a" ), "Unexpected index." );
		assertEquals( -1, list.indexOf( "b" ), "Unexpected index." );
		list.add( "b" );
		assertEquals( 1, list.indexOf( "b" ), "Unexpected index." );
		assertEquals( -1, list.indexOf( "c" ), "Unexpected index." );
		list.add( "c" );
		assertEquals( 2, list.indexOf( "c" ), "Unexpected index." );
		assertEquals( -1, list.indexOf( "d" ), "Unexpected index." );
		list.add( "b" );
		assertEquals( 1, list.indexOf( "b" ), "Unexpected index." );
		list.add( "a" );
		assertEquals( 0, list.indexOf( "a" ), "Unexpected index." );
		list.add( "c" );
		assertEquals( asList( "a", "b", "c", "b", "a", "c" ), list, "Unexpected elements." );
		assertEquals( 2, list.indexOf( "c" ), "Unexpected index." );

		list.add( 1, "z" );
		assertEquals( asList( "a", "z", "b", "c", "b", "a", "c" ), list, "Unexpected elements." );
		assertEquals( 0, list.indexOf( "a" ), "Unexpected index." );
		assertEquals( 2, list.indexOf( "b" ), "Unexpected index." );
		assertEquals( 3, list.indexOf( "c" ), "Unexpected index." );

		list.remove( 1 );
		assertEquals( asList( "a", "b", "c", "b", "a", "c" ), list, "Unexpected elements." );
		assertEquals( 0, list.indexOf( "a" ), "Unexpected index." );
		assertEquals( 1, list.indexOf( "b" ), "Unexpected index." );
		assertEquals( 2, list.indexOf( "c" ), "Unexpected index." );

		list.removeFirst();
		list.removeFirst();
		assertEquals( asList( "c", "b", "a", "c" ), list, "Unexpected elements." );
		assertEquals( 2, list.indexOf( "a" ), "Unexpected index." );
		assertEquals( 1, list.indexOf( "b" ), "Unexpected index." );
		assertEquals( 0, list.indexOf( "c" ), "Unexpected index." );

		assertEquals( -1, list.indexOf( null ), "Unexpected index." );
	}

	@Test
	void testLastIndexOf()
	{
		List<String> list = this.list;

		list.add( "a" );
		assertEquals( 0, list.lastIndexOf( "a" ), "Unexpected index." );
		assertEquals( -1, list.lastIndexOf( "b" ), "Unexpected index." );
		list.add( "b" );
		assertEquals( 1, list.lastIndexOf( "b" ), "Unexpected index." );
		assertEquals( -1, list.lastIndexOf( "c" ), "Unexpected index." );
		list.add( "c" );
		assertEquals( 2, list.lastIndexOf( "c" ), "Unexpected index." );
		assertEquals( -1, list.lastIndexOf( "d" ), "Unexpected index." );
		list.add( "b" );
		assertEquals( 3, list.lastIndexOf( "b" ), "Unexpected index." );
		list.add( "a" );
		assertEquals( 4, list.lastIndexOf( "a" ), "Unexpected index." );
		list.add( "c" );
		assertEquals( asList( "a", "b", "c", "b", "a", "c" ), list, "Unexpected elements." );
		assertEquals( 5, list.lastIndexOf( "c" ), "Unexpected index." );

		list.add( 4, "z" );
		assertEquals( asList( "a", "b", "c", "b", "z", "a", "c" ), list, "Unexpected elements." );
		assertEquals( 5, list.lastIndexOf( "a" ), "Unexpected index." );
		assertEquals( 3, list.lastIndexOf( "b" ), "Unexpected index." );
		assertEquals( 6, list.lastIndexOf( "c" ), "Unexpected index." );

		list.remove( 4 );
		assertEquals( asList( "a", "b", "c", "b", "a", "c" ), list, "Unexpected elements." );
		assertEquals( 4, list.lastIndexOf( "a" ), "Unexpected index." );
		assertEquals( 3, list.lastIndexOf( "b" ), "Unexpected index." );
		assertEquals( 5, list.lastIndexOf( "c" ), "Unexpected index." );

		list.remove( 5 );
		list.remove( 4 );
		assertEquals( asList( "a", "b", "c", "b" ), list, "Unexpected elements." );
		assertEquals( 0, list.lastIndexOf( "a" ), "Unexpected index." );
		assertEquals( 3, list.lastIndexOf( "b" ), "Unexpected index." );
		assertEquals( 2, list.lastIndexOf( "c" ), "Unexpected index." );
	}

	@Test
	void testListIterator()
	{
		List<String> list = this.list;
		ListIterator<String> iterator = list.listIterator();

		assertFalse( iterator.hasNext(), "Expected no next element." );
		assertThrows( NoSuchElementException.class, iterator::next );

		iterator.add( "a" );
		iterator.add( "b" );
		assertEquals( asList( "a", "b" ), list, "Unexpected elements." );
		assertEquals( 0, list.indexOf( "a" ), "Unexpected index." );
		assertEquals( 1, list.indexOf( "b" ), "Unexpected index." );
		assertThrows( IllegalStateException.class, iterator::remove, "Remove is not possible after add." );
		assertThrows( IllegalStateException.class, () -> iterator.set( "c" ), "Set is not possible after add." );

		assertFalse( iterator.hasNext(), "Add should insert before cursor." );
		assertTrue( iterator.hasPrevious(), "Add should insert before cursor." );
		assertEquals( 2, iterator.nextIndex(), "Add should insert before cursor." );
		assertEquals( 1, iterator.previousIndex(), "Add should insert before cursor." );

		assertEquals( "b", iterator.previous(), "Unexpected previous element." );
		assertEquals( "a", iterator.previous(), "Unexpected previous element." );
		assertThrows( NoSuchElementException.class, iterator::previous );

		assertEquals( "a", iterator.next(), "Unexpected next element." );
		assertEquals( "b", iterator.next(), "Unexpected next element." );
		assertThrows( NoSuchElementException.class, iterator::next );

		iterator.add( "c" );
		assertEquals( 3, iterator.nextIndex(), "Unexpected next index." );
		assertEquals( 2, iterator.previousIndex(), "Unexpected previous index." );
		assertEquals( "c", iterator.previous(), "Unexpected previous element." );
		assertEquals( 2, iterator.nextIndex(), "Unexpected next index." );
		assertEquals( 1, iterator.previousIndex(), "Unexpected previous index." );
		assertEquals( "b", iterator.previous(), "Unexpected previous element." );
		assertEquals( 1, iterator.nextIndex(), "Unexpected next index." );
		assertEquals( 0, iterator.previousIndex(), "Unexpected previous index." );
		assertEquals( "b", iterator.next(), "Unexpected next element." );
		assertEquals( 2, iterator.nextIndex(), "Unexpected next index." );
		assertEquals( 1, iterator.previousIndex(), "Unexpected previous index." );
		iterator.remove();
		assertEquals( asList( "a", "c" ), list, "Unexpected elements." );
		assertThrows( IllegalStateException.class, iterator::remove, "Can't remove twice." );
		assertEquals( 1, iterator.nextIndex(), "Unexpected next index." );
		assertEquals( 0, iterator.previousIndex(), "Unexpected previous index." );
		assertThrows( IllegalStateException.class, () -> iterator.set( "d" ), "Set is not possible after remove." );
		iterator.add( "b" );
		assertEquals( 2, iterator.nextIndex(), "Unexpected next index." );
		assertEquals( 1, iterator.previousIndex(), "Unexpected previous index." );
		assertEquals( asList( "a", "b", "c" ), list, "Unexpected elements." );

		assertEquals( "b", iterator.previous(), "Unexpected previous element." );
		assertEquals( 1, iterator.nextIndex(), "Unexpected next index." );
		assertEquals( 0, iterator.previousIndex(), "Unexpected previous index." );
		iterator.remove();
		assertEquals( asList( "a", "c" ), list, "Unexpected elements." );
		assertEquals( 1, iterator.nextIndex(), "Unexpected next index." );
		assertEquals( 0, iterator.previousIndex(), "Unexpected previous index." );
		iterator.add( "b" );
		assertEquals( 2, iterator.nextIndex(), "Unexpected next index." );
		assertEquals( 1, iterator.previousIndex(), "Unexpected previous index." );

		assertEquals( "c", iterator.next(), "Unexpected next element." );
		iterator.set( "d" );
		assertEquals( asList( "a", "b", "d" ), list, "Unexpected elements." );
		iterator.remove();
		assertEquals( asList( "a", "b" ), list, "Unexpected elements." );
	}

	@Test
	void testRemove()
	{
		List<String> list = this.list;
		list.add( "a" );
		list.add( "b" );
		list.add( "c" );
		list.add( "a" );
		list.add( "b" );
		list.add( "c" );

		assertTrue( list.remove( "b" ), "Unexpected result." );
		assertEquals( asList( "a", "c", "a", "b", "c" ), list, "Unexpected elements." );
		assertEquals( 0, list.indexOf( "a" ), "Unexpected index." );
		assertEquals( 3, list.indexOf( "b" ), "Unexpected index." );
		assertEquals( 1, list.indexOf( "c" ), "Unexpected index." );
		assertEquals( 2, list.lastIndexOf( "a" ), "Unexpected index." );
		assertEquals( 3, list.lastIndexOf( "b" ), "Unexpected index." );
		assertEquals( 4, list.lastIndexOf( "c" ), "Unexpected index." );

		assertTrue( list.remove( "b" ), "Unexpected result." );
		assertEquals( asList( "a", "c", "a", "c" ), list, "Unexpected elements." );
		assertEquals( 0, list.indexOf( "a" ), "Unexpected index." );
		assertEquals( -1, list.indexOf( "b" ), "Unexpected index." );
		assertEquals( 1, list.indexOf( "c" ), "Unexpected index." );
		assertEquals( 2, list.lastIndexOf( "a" ), "Unexpected index." );
		assertEquals( -1, list.lastIndexOf( "b" ), "Unexpected index." );
		assertEquals( 3, list.lastIndexOf( "c" ), "Unexpected index." );

		assertFalse( list.remove( "b" ), "Unexpected result." );
		assertEquals( asList( "a", "c", "a", "c" ), list, "Unexpected elements." );

		assertTrue( list.remove( "a" ), "Unexpected result." );
		assertEquals( asList( "c", "a", "c" ), list, "Unexpected elements." );
		assertEquals( 1, list.indexOf( "a" ), "Unexpected index." );
		assertEquals( -1, list.indexOf( "b" ), "Unexpected index." );
		assertEquals( 0, list.indexOf( "c" ), "Unexpected index." );
		assertEquals( 1, list.lastIndexOf( "a" ), "Unexpected index." );
		assertEquals( -1, list.lastIndexOf( "b" ), "Unexpected index." );
		assertEquals( 2, list.lastIndexOf( "c" ), "Unexpected index." );

		assertTrue( list.remove( "c" ), "Unexpected result." );
		assertEquals( asList( "a", "c" ), list, "Unexpected elements." );
		assertEquals( 0, list.indexOf( "a" ), "Unexpected index." );
		assertEquals( -1, list.indexOf( "b" ), "Unexpected index." );
		assertEquals( 1, list.indexOf( "c" ), "Unexpected index." );
		assertEquals( 0, list.lastIndexOf( "a" ), "Unexpected index." );
		assertEquals( -1, list.lastIndexOf( "b" ), "Unexpected index." );
		assertEquals( 1, list.lastIndexOf( "c" ), "Unexpected index." );

		assertTrue( list.remove( "c" ), "Unexpected result." );
		assertEquals( singletonList( "a" ), list, "Unexpected elements." );
		assertEquals( 0, list.indexOf( "a" ), "Unexpected index." );
		assertEquals( -1, list.indexOf( "b" ), "Unexpected index." );
		assertEquals( -1, list.indexOf( "c" ), "Unexpected index." );
		assertEquals( 0, list.lastIndexOf( "a" ), "Unexpected index." );
		assertEquals( -1, list.lastIndexOf( "b" ), "Unexpected index." );
		assertEquals( -1, list.lastIndexOf( "c" ), "Unexpected index." );

		assertFalse( list.remove( "c" ), "Unexpected result." );
		assertEquals( singletonList( "a" ), list, "Unexpected elements." );

		assertTrue( list.remove( "a" ), "Unexpected result." );
		assertEquals( emptyList(), list, "Unexpected elements." );
		assertEquals( -1, list.indexOf( "a" ), "Unexpected index." );
		assertEquals( -1, list.indexOf( "b" ), "Unexpected index." );
		assertEquals( -1, list.indexOf( "c" ), "Unexpected index." );
		assertEquals( -1, list.lastIndexOf( "a" ), "Unexpected index." );
		assertEquals( -1, list.lastIndexOf( "b" ), "Unexpected index." );
		assertEquals( -1, list.lastIndexOf( "c" ), "Unexpected index." );

		assertFalse( list.remove( "a" ), "Unexpected result." );
	}

	@Test
	void testRemoveIndex()
	{
		List<String> list = this.list;
		list.add( "a" );
		list.add( "b" );
		list.add( "c" );
		list.add( "a" );
		list.add( "b" );
		list.add( "c" );

		assertEquals( "c", list.remove( 2 ), "Unexpected element." );
		assertEquals( asList( "a", "b", "a", "b", "c" ), list, "Unexpected elements." );
		assertEquals( 0, list.indexOf( "a" ), "Unexpected index." );
		assertEquals( 1, list.indexOf( "b" ), "Unexpected index." );
		assertEquals( 4, list.indexOf( "c" ), "Unexpected index." );
		assertEquals( 2, list.lastIndexOf( "a" ), "Unexpected index." );
		assertEquals( 3, list.lastIndexOf( "b" ), "Unexpected index." );
		assertEquals( 4, list.lastIndexOf( "c" ), "Unexpected index." );

		assertEquals( "c", list.remove( 4 ), "Unexpected element." );
		assertEquals( asList( "a", "b", "a", "b" ), list, "Unexpected elements." );
		assertEquals( 0, list.indexOf( "a" ), "Unexpected index." );
		assertEquals( 1, list.indexOf( "b" ), "Unexpected index." );
		assertEquals( -1, list.indexOf( "c" ), "Unexpected index." );
		assertEquals( 2, list.lastIndexOf( "a" ), "Unexpected index." );
		assertEquals( 3, list.lastIndexOf( "b" ), "Unexpected index." );
		assertEquals( -1, list.lastIndexOf( "c" ), "Unexpected index." );
	}

	@Test
	void testRemoveAll()
	{
		List<String> list = this.list;
		list.add( "a" );
		list.add( "b" );
		list.add( "c" );
		list.add( "a" );
		list.add( "b" );
		list.add( "c" );

		assertFalse( list.removeAll( singletonList( "d" ) ), "Unexpected result." );
		assertEquals( asList( "a", "b", "c", "a", "b", "c" ), list, "Unexpected elements." );

		assertTrue( list.removeAll( asList( "a", "c" ) ), "Unexpected result." );
		assertEquals( asList( "b", "b" ), list, "Unexpected elements." );
		assertEquals( -1, list.indexOf( "a" ), "Unexpected index." );
		assertEquals( 0, list.indexOf( "b" ), "Unexpected index." );
		assertEquals( -1, list.indexOf( "c" ), "Unexpected index." );
		assertEquals( -1, list.lastIndexOf( "a" ), "Unexpected index." );
		assertEquals( 1, list.lastIndexOf( "b" ), "Unexpected index." );
		assertEquals( -1, list.lastIndexOf( "c" ), "Unexpected index." );
	}

	@Test
	void testRetainAll()
	{
		List<String> list = this.list;
		list.add( "a" );
		list.add( "b" );
		list.add( "c" );
		list.add( "a" );
		list.add( "b" );
		list.add( "c" );

		assertTrue( list.retainAll( asList( "a", "c" ) ), "Unexpected result." );
		assertEquals( asList( "a", "c", "a", "c" ), list, "Unexpected elements." );
		assertEquals( 0, list.indexOf( "a" ), "Unexpected index." );
		assertEquals( -1, list.indexOf( "b" ), "Unexpected index." );
		assertEquals( 1, list.indexOf( "c" ), "Unexpected index." );
		assertEquals( 2, list.lastIndexOf( "a" ), "Unexpected index." );
		assertEquals( -1, list.lastIndexOf( "b" ), "Unexpected index." );
		assertEquals( 3, list.lastIndexOf( "c" ), "Unexpected index." );

		assertFalse( list.retainAll( asList( "a", "c" ) ), "Unexpected result." );
	}

	@Test
	void testRemoveRange()
	{
		HashList<String> list = this.list;
		list.add( "a" );
		list.add( "b" );
		list.add( "c" );
		list.add( "a" );
		list.add( "b" );
		list.add( "c" );

		list.removeRange( 2, 4 );
		assertEquals( asList( "a", "b", "b", "c" ), list, "Unexpected elements." );
		assertEquals( 0, list.indexOf( "a" ), "Unexpected index." );
		assertEquals( 1, list.indexOf( "b" ), "Unexpected index." );
		assertEquals( 3, list.indexOf( "c" ), "Unexpected index." );
		assertEquals( 0, list.lastIndexOf( "a" ), "Unexpected index." );
		assertEquals( 2, list.lastIndexOf( "b" ), "Unexpected index." );
		assertEquals( 3, list.lastIndexOf( "c" ), "Unexpected index." );
	}

	@Test
	void testSet()
	{
		List<String> list = this.list;
		list.add( "a" );
		list.add( "b" );
		list.add( "c" );
		list.add( "a" );
		list.add( "b" );
		list.add( "c" );

		list.set( 2, "d" );
		assertEquals( asList( "a", "b", "d", "a", "b", "c" ), list, "Unexpected elements." );
		assertEquals( 0, list.indexOf( "a" ), "Unexpected index." );
		assertEquals( 1, list.indexOf( "b" ), "Unexpected index." );
		assertEquals( 5, list.indexOf( "c" ), "Unexpected index." );
		assertEquals( 2, list.indexOf( "d" ), "Unexpected index." );
		assertEquals( 3, list.lastIndexOf( "a" ), "Unexpected index." );
		assertEquals( 4, list.lastIndexOf( "b" ), "Unexpected index." );
		assertEquals( 5, list.lastIndexOf( "c" ), "Unexpected index." );
		assertEquals( 2, list.lastIndexOf( "d" ), "Unexpected index." );

		list.set( 4, "d" );
		assertEquals( asList( "a", "b", "d", "a", "d", "c" ), list, "Unexpected elements." );
		assertEquals( 0, list.indexOf( "a" ), "Unexpected index." );
		assertEquals( 1, list.indexOf( "b" ), "Unexpected index." );
		assertEquals( 5, list.indexOf( "c" ), "Unexpected index." );
		assertEquals( 2, list.indexOf( "d" ), "Unexpected index." );
		assertEquals( 3, list.lastIndexOf( "a" ), "Unexpected index." );
		assertEquals( 1, list.lastIndexOf( "b" ), "Unexpected index." );
		assertEquals( 5, list.lastIndexOf( "c" ), "Unexpected index." );
		assertEquals( 4, list.lastIndexOf( "d" ), "Unexpected index." );

		list.set( 5, "d" );
		assertEquals( asList( "a", "b", "d", "a", "d", "d" ), list, "Unexpected elements." );
		assertEquals( 0, list.indexOf( "a" ), "Unexpected index." );
		assertEquals( 1, list.indexOf( "b" ), "Unexpected index." );
		assertEquals( -1, list.indexOf( "c" ), "Unexpected index." );
		assertEquals( 2, list.indexOf( "d" ), "Unexpected index." );
		assertEquals( 3, list.lastIndexOf( "a" ), "Unexpected index." );
		assertEquals( 1, list.lastIndexOf( "b" ), "Unexpected index." );
		assertEquals( -1, list.lastIndexOf( "c" ), "Unexpected index." );
		assertEquals( 5, list.lastIndexOf( "d" ), "Unexpected index." );
	}

	@Test
	void testIndexOfOrAdd()
	{
		HashList<String> list = this.list;
		list.add( "a" );
		list.add( "b" );
		list.add( "c" );
		list.add( "a" );
		list.add( "b" );
		assertEquals( 0, list.indexOfOrAdd( "a" ), "Unexpected index." );
		assertEquals( 1, list.indexOfOrAdd( "b" ), "Unexpected index." );
		assertEquals( 2, list.indexOfOrAdd( "c" ), "Unexpected index." );
		assertEquals( 5, list.indexOfOrAdd( "d" ), "Unexpected index." );
		assertEquals( asList( "a", "b", "c", "a", "b", "d" ), list, "Unexpected elements." );
	}

	@Test
	void removeLast()
	{
		list.addAll( asList( "a", "b", "c" ) );

		assertEquals( "c", list.removeLast() );

		assertEquals( -1, list.indexOf( "c" ) );
		assertEquals( 1, list.indexOf( "b" ) );
	}
}
