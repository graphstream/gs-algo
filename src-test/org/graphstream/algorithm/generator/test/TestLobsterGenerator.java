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

import org.graphstream.algorithm.generator.LobsterGenerator;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;
import org.junit.Test;

/**
 * Parameters that make the generation impossible are rejected up front instead
 * of making nextEvents() loop forever (issue #358).
 */
public class TestLobsterGenerator {

	@Test(timeout = 5000, expected = IllegalArgumentException.class)
	public void testMaxDegreeOneIsRejected() {
		generate(new LobsterGenerator(1, 1), 10);
	}

	@Test(timeout = 5000, expected = IllegalArgumentException.class)
	public void testMaxDistanceZeroIsRejected() {
		generate(new LobsterGenerator(0, 5), 10);
	}

	@Test(timeout = 5000, expected = IllegalArgumentException.class)
	public void testNegativeMaxDistanceIsRejected() {
		generate(new LobsterGenerator(-1), 10);
	}

	/** Smallest valid parameters: a path (degree 2, distance 1 = only the path). */
	@Test(timeout = 5000)
	public void testSmallestValidParameters() {
		Graph g = generate(new LobsterGenerator(1, 2), 50);
		assertEquals(51, g.getNodeCount());
		assertEquals(50, g.getEdgeCount());
		for (Node n : g)
			assertTrue(n.getDegree() <= 2);
	}

	/** Default and unbounded degree keep working. */
	@Test(timeout = 5000)
	public void testDefaultAndUnboundedDegree() {
		Graph g = generate(new LobsterGenerator(), 100);
		assertEquals(101, g.getNodeCount());
		assertEquals(100, g.getEdgeCount());

		g = generate(new LobsterGenerator(3, 4), 100);
		assertEquals(101, g.getNodeCount());
		for (Node n : g)
			assertTrue(n.getDegree() <= 4);
	}

	private static Graph generate(LobsterGenerator gen, int steps) {
		Graph g = new SingleGraph("lobster");
		gen.setRandomSeed(42);
		gen.addSink(g);
		gen.begin();
		for (int i = 0; i < steps; i++)
			gen.nextEvents();
		gen.end();
		return g;
	}
}
