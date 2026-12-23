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

import java.util.*;

import org.jspecify.annotations.*;

/**
 * Adds index hashing to a {@link ArrayList} to provide fast {@link #contains}
 * and {@link #indexOf} lookups. Modifications are rather costly, except for
 * adding an element to the end of the list.
 *
 * <p>This collection does not support {@code null} elements.
 *
 * @param <E> Element type.
 *
 * @author Peter S. Heijnen
 * @author Gerrit Meinders
 */
@SuppressWarnings( { "ClassExtendsConcreteCollection", "AccessingNonPublicFieldOfAnotherObject" } )
public class HashList<E>
extends ArrayList<E>
{
	/**
	 * Serialize data version.
	 */
	private static final long serialVersionUID = 8621248016512642421L;

	/**
	 * Maps {@link Object#hashCode()} to {@link HashSet}s with element indices.
	 */
	private final Map<Integer, List<Entry<E>>> indexHashMap = new HashMap<>();

	/**
	 * Construct empty list.
	 */
	public HashList()
	{
	}

	/**
	 * Construct list will all contents from the specified collection.
	 *
	 * @param collection Collection with initial contents.
	 */
	public HashList( Collection<? extends E> collection )
	{
		addAll( collection );
	}

	@Override
	public boolean add( E element )
	{
		add( size(), element );
		return true;
	}

	/**
	 * Convenience method to implement common application of {@link HashList}:
	 * get index of {@code element} in list if it already exists or add it
	 * to the end of the list, and return the index of the {@code element}
	 * in the list.
	 *
	 * @param element Element to get index of or add to end of the list.
	 *
	 * @return Index of object in list.
	 */
	public int indexOfOrAdd( E element )
	{
		Entry<E> entry = getOrAddEntry( element );
		int result = entry.index;

		if ( result < 0 )
		{
			result = size();
			entry.index = result;
			entry.lastIndex = result;
			super.add( result, element );
		}

		return result;
	}

	@Override
	public void add( int index, @Nullable E element )
	{
		if ( element == null )
		{
			throw new NullPointerException( "null is not allowed" );
		}

		/*
		 * Increment index of all trailing elements.
		 */
		if ( index < size() )
		{
			incrementIndices( index );
		}

		/*
		 * Add index to map.
		 */
		Entry<E> entry = getOrAddEntry( element );
		entry.add( index );

		super.add( index, element );
	}

	@Override
	public boolean addAll( Collection<? extends E> collection )
	{
		for ( E element : collection )
		{
			add( element );
		}

		return !collection.isEmpty();
	}

	@Override
	public boolean addAll( int index, Collection<? extends E> collection )
	{
		int i = index;

		for ( E element : collection )
		{
			add( i++, element );
		}

		return !collection.isEmpty();
	}

	@Override
	public void clear()
	{
		super.clear();
		indexHashMap.clear();
	}

	@Override
	public boolean contains( @Nullable Object object )
	{
		return ( indexOf( object ) >= 0 );
	}

	@Override
	public boolean containsAll( Collection<?> collection )
	{
		boolean result = true;

		for ( Object element : collection )
		{
			if ( !contains( element ) )
			{
				result = false;
				break;
			}
		}

		return result;
	}

	@Override
	public int indexOf( @Nullable Object object )
	{
		int result = -1;

		if ( object != null )
		{
			List<Entry<E>> entries = indexHashMap.get( object.hashCode() );
			if ( entries != null )
			{
				for ( Entry<E> entry : entries )
				{
					if ( object.equals( entry.element ) )
					{
						result = entry.index;
						break;
					}
				}
			}
		}

		return result;
	}

	@Override
	public int lastIndexOf( @Nullable Object object )
	{
		int result = -1;

		if ( object != null )
		{
			List<Entry<E>> entries = indexHashMap.get( object.hashCode() );
			if ( entries != null )
			{
				for ( Entry<E> entry : entries )
				{
					if ( object.equals( entry.element ) )
					{
						result = entry.lastIndex;
						break;
					}
				}
			}
		}

		return result;
	}

	@Override
	public ListIterator<E> listIterator()
	{
		return new HashListIterator();
	}

	// ArrayList implements these without calling remove(int), which keeps the index.
	@Override
	public E removeFirst()
	{
		if ( isEmpty() )
		{
			throw new NoSuchElementException();
		}
		return remove( 0 );
	}

	@Override
	public E removeLast()
	{
		if ( isEmpty() )
		{
			throw new NoSuchElementException();
		}
		return remove( size() - 1 );
	}

	@Override
	public E remove( int index )
	{
		E element = get( index );

		removeFromEntry( index, element );

		/*
		 * Decrement index of all trailing elements.
		 */
		if ( index < size() - 1 )
		{
			decrementIndices( index );
		}

		super.remove( index );

		return element;
	}

	@Override
	public boolean remove( Object object )
	{
		boolean result;

		int index = indexOf( object );
		if ( index >= 0 )
		{
			remove( index );
			result = true;
		}
		else
		{
			result = false;
		}

		return result;
	}

	@Override
	public boolean removeAll( Collection<?> collection )
	{
		return removeOrRetainAll( collection, true );
	}

	@Override
	public boolean retainAll( Collection<?> collection )
	{
		return removeOrRetainAll( collection, false );
	}

	/**
	 * Performs a 'remove all' or 'retain all' operation.
	 *
	 * @param collection Elements to remove/retain.
	 * @param remove     {@code true} to remove; {@code false} to retain.
	 *
	 * @return {@code true} if the list changed.
	 */
	private boolean removeOrRetainAll( @Nullable Collection<?> collection, boolean remove )
	{
		if ( collection == null )
		{
			throw new NullPointerException( "collection is null" );
		}

		boolean result = false;

		int index = 0;
		while ( index < size() )
		{
			E element = get( index );
			if ( collection.contains( element ) == remove )
			{
				remove( index );
				result = true;
			}
			else
			{
				index++;
			}
		}

		return result;
	}

	@Override
	protected void removeRange( int fromIndex, int toIndex )
	{
		for ( int toRemove = toIndex - fromIndex; toRemove > 0; toRemove-- )
		{
			remove( fromIndex );
		}
	}

	@Override
	public E set( int index, E element )
	{
		E oldElement = get( index );

		if ( !element.equals( oldElement ) )
		{
			removeFromEntry( index, oldElement );
			getOrAddEntry( element ).add( index );
		}

		return super.set( index, element );
	}

	/**
	 * Iterator for {@link HashList}. This extends {@link ListIterator} to
	 * make sure {@link HashList#indexHashMap} is updated when changes are
	 * made using the {@link #add}, {@link #set} or {@link #remove} methods.
	 */
	private class HashListIterator
	implements ListIterator<E>
	{
		/**
		 * Index of current element.
		 */
		int index = 0;

		/**
		 * Index that can be removed with {@link #remove()}.
		 */
		int lastIndex = -1;

		@Override
		public void add( E element )
		{
			HashList.this.add( index++, element );
			lastIndex = -1;
		}

		@Override
		public boolean hasNext()
		{
			return index < size();
		}

		@Override
		public boolean hasPrevious()
		{
			return ( index > 0 );
		}

		@Override
		public E next()
		{
			if ( !hasNext() )
			{
				//noinspection NewExceptionWithoutArguments
				throw new NoSuchElementException();
			}

			lastIndex = index;
			return get( index++ );
		}

		@Override
		public int nextIndex()
		{
			return index;
		}

		@Override
		public E previous()
		{
			if ( !hasPrevious() )
			{
				//noinspection NewExceptionWithoutArguments
				throw new NoSuchElementException();
			}

			int index = --this.index;
			lastIndex = index;

			return get( index );
		}

		@Override
		public int previousIndex()
		{
			return index - 1;
		}

		@Override
		public void remove()
		{
			if ( lastIndex == -1 )
			{
				throw new IllegalStateException( "call next or previous first" );
			}

			HashList.this.remove( lastIndex );
			index = lastIndex;
			lastIndex = -1;
		}

		@Override
		public void set( E value )
		{
			if ( lastIndex == -1 )
			{
				throw new IllegalStateException( "call next or previous first" );
			}

			HashList.this.set( lastIndex, value );
		}
	}

	/**
	 * Returns the entry for the given element or {@code null} if not found.
	 *
	 * @param element Element to find.
	 * @param entries Entries to search in.
	 *
	 * @return Entry for the element; {@code null} if not found.
	 */
	private @Nullable Entry<E> findEntry( E element, List<Entry<E>> entries )
	{
		Entry<E> result = null;
		for ( Entry<E> index : entries )
		{
			if ( element.equals( index.element ) )
			{
				result = index;
				break;
			}
		}
		return result;
	}

	/**
	 * Returns the entry for the given element, creating a new entry if needed.
	 * If a new entry is created, its index is initially {@code -1}.
	 *
	 * @param element Element to get an entry for.
	 *
	 * @return Entry for the element.
	 */
	private Entry<E> getOrAddEntry( E element )
	{
		Integer hashCode = element.hashCode();
		List<Entry<E>> entries = indexHashMap.computeIfAbsent( hashCode, k -> new ArrayList<>() );
		Entry<E> entry = findEntry( element, entries );
		if ( entry == null )
		{
			entry = new Entry<>( element );
			entries.add( entry );
		}
		return entry;
	}

	/**
	 * Updates the entry for the given element, because the element was removed
	 * at the specified index.
	 *
	 * @param index   Index where the element was removed.
	 * @param element Removed element.
	 */
	private void removeFromEntry( int index, E element )
	{
		/*
		 * Remove index from map.
		 */
		Integer hashCode = element.hashCode();

		List<Entry<E>> entries = indexHashMap.get( hashCode );
		Entry<E> entry = findEntry( element, entries );
		assert entry != null : "There must be an entry for every index.";

		if ( entry.index == index )
		{
			if ( entry.lastIndex == index )
			{
				// Only occurrence of this element. Remove the entry.
				entries.remove( entry );

				// Clean up the hash map if needed.
				if ( entries.isEmpty() )
				{
					indexHashMap.remove( hashCode );
				}
			}
			else
			{
				// This is the first occurrence. Find the next index.
				int newIndex = -1;
				for ( int i = index + 1, n = entry.lastIndex; i <= n; i++ )
				{
					if ( element.equals( get( i ) ) )
					{
						newIndex = i;
						break;
					}
				}
				assert newIndex != -1 : "Element must at least be present at last index.";
				entry.index = newIndex;// + ( decrementFix ? 1 : 0 ); // In case the index will be decremented during the same operation.
			}
		}
		else if ( entry.lastIndex == index )
		{
			// This is the last occurrence. Find the previous index.
			int newLastIndex = -1;
			for ( int i = index - 1, n = entry.index; i >= n; i-- )
			{
				if ( element.equals( get( i ) ) )
				{
					newLastIndex = i;
					break;
				}
			}
			assert newLastIndex != -1 : "Element must at least be present at last index.";
			entry.lastIndex = newLastIndex;
		}
	}

	/**
	 * Increments element indices starting with the specified index.
	 *
	 * @param index Start index.
	 */
	private void incrementIndices( int index )
	{
		for ( Map.Entry<Integer, List<Entry<E>>> hashEntry : indexHashMap.entrySet() )
		{
			for ( Entry<E> entry : hashEntry.getValue() )
			{
				if ( entry.index >= index )
				{
					entry.index++;
					entry.lastIndex++;
				}
				else if ( entry.lastIndex >= index )
				{
					entry.lastIndex++;
				}
			}
		}
	}

	/**
	 * Decrements element indices starting with the specified index.
	 *
	 * @param index Start index.
	 */
	private void decrementIndices( int index )
	{
		for ( Map.Entry<Integer, List<Entry<E>>> hashEntry : indexHashMap.entrySet() )
		{
			for ( Entry<E> entry : hashEntry.getValue() )
			{
				if ( entry.index >= index )
				{
					entry.index--;
					entry.lastIndex--;
				}
				else if ( entry.lastIndex >= index )
				{
					entry.lastIndex--;
				}
			}
		}
	}

	/**
	 * Keeps track of the first and last index of one distinct element.
	 *
	 * @param <E> Element type.
	 */
	private static class Entry<E>
	{
		/**
		 * Element represented by this entry.
		 */
		private final E element;

		/**
		 * First index in the list.
		 */
		private int index;

		/**
		 * Last index in the list.
		 */
		private int lastIndex;

		/**
		 * Constructs a new instance.
		 *
		 * @param element Element to track first and last index for.
		 */
		private Entry( E element )
		{
			this.element = element;
			index = -1;
			lastIndex = -1;
		}

		/**
		 * Updates the entry when the element is added at the specified index.
		 *
		 * @param index Index where the element is added.
		 */
		public void add( int index )
		{
			assert index >= 0;
			if ( ( this.index == -1 ) || ( index < this.index ) )
			{
				this.index = index;
			}
			if ( ( lastIndex == -1 ) || ( index > lastIndex ) )
			{
				lastIndex = index;
			}
		}
	}
}
