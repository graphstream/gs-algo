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

import java.util.stream.Collectors;

import org.graphstream.algorithm.APSP;
import org.graphstream.algorithm.APSP.APSPInfo;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Path;
import org.graphstream.graph.implementations.MultiGraph;
import org.junit.Test;

/**
 * APSP on multigraphs: among parallel edges the cheapest one is used, for the
 * lengths and for the paths (issue graphstream/gs-core#52).
 */
public class TestAPSPMultiGraph {

	// Double weights: Path.getPathWeight() of gs-core 2.0 only accepts Double
	// (graphstream/gs-core#373).
	private static Graph multigraph() {
		Graph g = new MultiGraph("g");
		g.addNode("0");
		g.addNode("1");
		g.addNode("2");
		g.addEdge("01", "0", "1", true).setAttribute("cost", 1.0);
		g.addEdge("10", "1", "0", true).setAttribute("cost", 10.0);
		g.addEdge("01b", "0", "1", true).setAttribute("cost", 5.0);
		g.addEdge("12b", "1", "2", true).setAttribute("cost", 7.0);
		g.addEdge("12", "1", "2", true).setAttribute("cost", 2.0);
		return g;
	}

	private static APSPInfo info(Graph g, String node) {
		return (APSPInfo) g.getNode(node).getAttribute(APSPInfo.ATTRIBUTE_NAME);
	}

	private static String edges(Path p) {
		return p.getEdgePath().stream().map(Edge::getId).collect(Collectors.joining(","));
	}

	@Test
	public void testDirected() {
		Graph g = multigraph();
		APSP apsp = new APSP(g, "cost", true);
		apsp.compute();

		assertEquals(1, info(g, "0").getLengthTo("1"), 0);
		assertEquals(10, info(g, "1").getLengthTo("0"), 0);
		assertEquals(2, info(g, "1").getLengthTo("2"), 0);
		assertEquals(3, info(g, "0").getLengthTo("2"), 0);
		assertEquals(-1, info(g, "2").getLengthTo("0"), 0);

		Path p = info(g, "0").getShortestPathTo("2");
		assertEquals("01,12", edges(p));
		assertEquals(3, p.getPathWeight("cost"), 0);
		assertEquals("10", edges(info(g, "1").getShortestPathTo("0")));
	}

	/** Without orientation, 1 -> 0 can use the edge of cost 1. */
	@Test
	public void testUndirected() {
		Graph g = multigraph();
		APSP apsp = new APSP(g, "cost", false);
		apsp.compute();

		assertEquals(1, info(g, "1").getLengthTo("0"), 0);
		assertEquals(3, info(g, "2").getLengthTo("0"), 0);
		Path p = info(g, "2").getShortestPathTo("0");
		assertEquals("12,01", edges(p));
		assertEquals(3, p.getPathWeight("cost"), 0);
	}
}
