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
package org.graphstream.algorithm.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Random;

import org.graphstream.algorithm.Toolkit;
import org.graphstream.algorithm.generator.RandomGenerator;
import org.graphstream.algorithm.util.RandomTools;
import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.SingleGraph;
import org.junit.Test;

/**
 * Edge cases of {@link RandomTools#binomial(int, double, Random)}, which used to
 * loop forever for p &gt;= 1 or n = 0 (issue #358).
 */
public class TestRandomTools {

	private final Random rnd = new Random(42);

	@Test(timeout = 5000)
	public void testBinomialEdgeCases() {
		assertEquals(0, RandomTools.binomial(0, 0.5, rnd));
		assertEquals(0, RandomTools.binomial(0, 1.0, rnd));
		assertEquals(0, RandomTools.binomial(10, 0.0, rnd));
		assertEquals(10, RandomTools.binomial(10, 1.0, rnd));
		assertEquals(10, RandomTools.binomial(10, 1.5, rnd));
		assertEquals(0, RandomTools.binomial(10, -0.5, rnd));
	}

	@Test(timeout = 5000)
	public void testBinomialRegularCase() {
		int n = 1000, sum = 0, runs = 200;
		for (int i = 0; i < runs; i++) {
			int x = RandomTools.binomial(n, 0.3, rnd);
			assertTrue(x >= 0 && x <= n);
			sum += x;
		}
		assertEquals(300, sum / (double) runs, 15);
	}

	@Test(timeout = 5000)
	public void testRandomPsubsetAll() {
		assertEquals(7, RandomTools.randomPsubset(7, 1.0, null, rnd).size());
	}

	/** "All the nodes/edges with probability 1" used to loop forever. */
	@Test(timeout = 5000)
	public void testToolkitRandomSetsWithProbabilityOne() {
		Graph g = new SingleGraph("g");
		g.addNode("A");
		g.addNode("B");
		g.addNode("C");
		g.addEdge("AB", "A", "B");
		g.addEdge("BC", "B", "C");
		assertEquals(3, Toolkit.randomNodeSet(g, 1.0, rnd).size());
		assertEquals(2, Toolkit.randomEdgeSet(g, 1.0, rnd).size());
	}

	/** RandomGenerator with edge removal and an average degree below 1 used to loop forever. */
	@Test(timeout = 5000)
	public void testRandomGeneratorSmallAverageDegree() {
		for (double degree : new double[] { 0.0, 0.5 }) {
			RandomGenerator gen = new RandomGenerator(degree);
			gen.setRandomSeed(42);
			Graph g = new SingleGraph("g");
			gen.addSink(g);
			gen.begin();
			for (int i = 0; i < 50; i++)
				gen.nextEvents();
			gen.end();
			assertEquals(51, g.getNodeCount());
		}
	}
}
