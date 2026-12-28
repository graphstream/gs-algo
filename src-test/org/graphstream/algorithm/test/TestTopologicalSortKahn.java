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
 *
 *
 * @since 2016-10-14
 * 
 * @author jordilaforge <8899ph@web.de>
 */
package org.graphstream.algorithm.test;

import org.graphstream.algorithm.TopologicalSortKahn;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class TestTopologicalSortKahn {

    Graph graph;

    @Before
    public void prepare() {
        graph = new SingleGraph("Graph");
        graph.addNode("0");
        graph.addNode("1");
        graph.addNode("2");
        graph.addNode("3");
        graph.addNode("4");
        graph.addNode("5");
        graph.addEdge("5-2", "5", "2", true);
        graph.addEdge("5-0", "5", "0", true);
        graph.addEdge("4-0", "4", "0", true);
        graph.addEdge("4-1", "4", "1", true);
        graph.addEdge("3-1", "3", "1", true);
        graph.addEdge("2-3", "2", "3", true);
    }

    /**
     * Several orderings are valid and the algorithm may return any of them (its
     * choice among source nodes depends on hash codes), so check the defining
     * property instead of comparing with a list of expected orderings: every node
     * appears exactly once, and each edge goes from an earlier to a later node.
     * The check is repeated on fresh graphs to cover several orderings.
     */
    @Test
    public void testTopologicalSortSmallGraph() {
        for (int run = 0; run < 100; run++) {
            prepare();
            TopologicalSortKahn sort = new TopologicalSortKahn();
            sort.init(graph);
            sort.compute();
            assertTopologicalOrder(sort.getSortedNodes());
        }
    }

    private void assertTopologicalOrder(List<Node> sorted) {
        List<String> ids = new ArrayList<>();
        sorted.forEach(n -> ids.add(n.getId()));

        Assert.assertEquals("not all nodes sorted: " + ids, graph.getNodeCount(), ids.size());
        Assert.assertEquals("duplicate nodes: " + ids, ids.size(), new HashSet<>(ids).size());

        graph.edges().forEach(e -> Assert.assertTrue("edge " + e.getId() + " not respected in " + ids,
                ids.indexOf(e.getSourceNode().getId()) < ids.indexOf(e.getTargetNode().getId())));
    }

    @Test(expected = IllegalStateException.class)
    public void testGraphWithCyclesShouldThrowException() {
        graph.addEdge("3-5", "3", "5", true);
        TopologicalSortKahn sort = new TopologicalSortKahn();
        sort.init(graph);
        sort.compute();
    }

    @Test(expected = IllegalStateException.class)
    public void testGraphWithNonDirectedEdgeShouldThrowException() {
        graph.addEdge("3-5", "3", "5");
        TopologicalSortKahn sort = new TopologicalSortKahn();
        sort.init(graph);
        sort.compute();
    }
}
