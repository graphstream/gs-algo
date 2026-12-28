/*
 * This file is part of GraphStream <http://graphstream-project.org>.
 *
 * GraphStream is a library whose purpose is to handle static or dynamic
 * graph, create them from scratch, file or any source and display them.
 *
 * This program is free software distributed under the terms of two licenses, the
 * CeCILL-C license that fits European law, and the GNU Lesser General Public
 * License. You can  use, modify and/ or redistribute the software under the terms
 * of the CeCILL-C license as circulated by CEA, CNRS and INRIA at the following
 * URL <http://www.cecill.info> or under the terms of the GNU LGPL as published by
 * the Free Software Foundation, either version 3 of the License, or (at your
 * option) any later version.
 *
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY
 * WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A
 * PARTICULAR PURPOSE.  See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 *
 * The fact that you are presently reading this means that you have had
 * knowledge of the CeCILL-C and LGPL licenses and that you accept their terms.
 */
package org.graphstream.algorithm.generator.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.graphstream.algorithm.generator.BarabasiAlbertGenerator;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;
import org.junit.Test;

/**
 * A number of links per step lower than 1 is rejected by the constructor,
 * instead of failing later inside nextEvents() with an unrelated message.
 */
public class TestBarabasiAlbertGenerator {

	@Test(expected = IllegalArgumentException.class)
	public void testZeroLinksIsRejected() {
		new BarabasiAlbertGenerator(0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testZeroExactLinksIsRejected() {
		new BarabasiAlbertGenerator(0, true);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testNegativeLinksIsRejected() {
		new BarabasiAlbertGenerator(-3);
	}

	@Test
	public void testExceptionMessageNamesTheParameter() {
		try {
			new BarabasiAlbertGenerator(0);
		} catch (IllegalArgumentException e) {
			assertTrue(e.getMessage().contains("maxLinksPerStep"));
			return;
		}
		throw new AssertionError("IllegalArgumentException expected");
	}

	/** The setter keeps its documented behaviour: values < 1 become 1. */
	@Test
	public void testSetterStillClampsToOne() {
		BarabasiAlbertGenerator gen = new BarabasiAlbertGenerator();
		gen.setMaxLinksPerStep(0);
		assertEquals(1, gen.getMaxLinksPerStep());
	}

	@Test
	public void testValidParameters() {
		Graph g = generate(new BarabasiAlbertGenerator(1), 100);
		assertEquals(102, g.getNodeCount());
		assertEquals(101, g.getEdgeCount());

		g = generate(new BarabasiAlbertGenerator(3, true), 100);
		assertEquals(102, g.getNodeCount());
		for (Node n : g)
			assertTrue(n.getDegree() >= 1);
	}

	private static Graph generate(BarabasiAlbertGenerator gen, int steps) {
		Graph g = new SingleGraph("g");
		gen.addSink(g);
		gen.setRandomSeed(42);
		gen.begin();
		for (int i = 0; i < steps; i++)
			gen.nextEvents();
		gen.end();
		return g;
	}
}
