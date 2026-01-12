/*
 * Sentilo
 *
 * Original version 1.4 Copyright (C) 2013 Institut Municipal d'Informàtica, Ajuntament de
 * Barcelona. Modified by Opentrends adding support for multitenant deployments and SaaS.
 * Modifications on version 1.5 Copyright (C) 2015 Opentrends Solucions i Sistemes, S.L.
 *
 *
 * This program is licensed and may be used, modified and redistributed under the terms of the
 * European Public License (EUPL), either version 1.1 or (at your option) any later version as soon
 * as they are approved by the European Commission.
 *
 * Alternatively, you may redistribute and/or modify this program under the terms of the GNU Lesser
 * General Public License as published by the Free Software Foundation; either version 3 of the
 * License, or (at your option) any later version.
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied.
 *
 * See the licenses for the specific language governing permissions, limitations and more details.
 *
 * You should have received a copy of the EUPL1.1 and the LGPLv3 licenses along with this program;
 * if not, you may find them at:
 *
 * https://joinup.ec.europa.eu/software/page/eupl/licence-eupl http://www.gnu.org/licenses/ and
 * https://www.gnu.org/licenses/lgpl.txt
 */
package org.sentilo.agent.relational.test.repository;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.apache.tomcat.jdbc.pool.DataSource;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.sentilo.agent.common.metrics.AgentMetricsCounter;
import org.sentilo.agent.common.repository.PendingEventsRepository;
import org.sentilo.agent.relational.repository.batch.BatchProcessMonitor;
import org.sentilo.agent.relational.repository.batch.BatchProcessResult;
import org.sentilo.common.test.AbstractBaseTest;
import org.springframework.test.util.ReflectionTestUtils;

public class BatchProcessMonitorTest extends AbstractBaseTest {

  @Mock
  private PendingEventsRepository pendingEventRepository;

  @Mock
  private BatchProcessResult result;

  @Mock
  private AgentMetricsCounter metricsCounters;

  @Mock
  private DataSource dataSource;

  @InjectMocks
  private BatchProcessMonitor monitor;

  @Before
  public void setUp() {
    MockitoAnnotations.initMocks(this);
  }

  @Test
  public void notifyBatchUpdateIsKo() throws Exception {
    when(result.getNumElementsPersisted()).thenReturn(0);
    when(result.getNumElementsToPersist()).thenReturn(10);

    monitor.notifyBatchUpdateIsDone(result);

    verify(pendingEventRepository).storePendingEvents(anyList());
    verify(metricsCounters).incrementOutputEvents(0);
    Assert.assertTrue(1 == (Long) ReflectionTestUtils.getField(monitor, "numTasksProcessed"));
    Assert.assertTrue(1 == (Long) ReflectionTestUtils.getField(monitor, "numTasksKo"));
    Assert.assertTrue(10 == (Long) ReflectionTestUtils.getField(monitor, "numPendingElements"));
    Assert.assertTrue(0 == (Long) ReflectionTestUtils.getField(monitor, "numTasksOk"));
  }

  @Test
  public void notifyBatchUpdateIsOk() throws Exception {
    when(result.getNumElementsPersisted()).thenReturn(10);

    monitor.notifyBatchUpdateIsDone(result);

    verify(pendingEventRepository, times(0)).storePendingEvents(anyList());
    verify(metricsCounters).incrementOutputEvents(10);
    Assert.assertTrue(1 == (Long) ReflectionTestUtils.getField(monitor, "numTasksProcessed"));
    Assert.assertTrue(0 == (Long) ReflectionTestUtils.getField(monitor, "numTasksKo"));
    Assert.assertTrue(0 == (Long) ReflectionTestUtils.getField(monitor, "numPendingElements"));
    Assert.assertTrue(1 == (Long) ReflectionTestUtils.getField(monitor, "numTasksOk"));
  }

  @Test
  public void writeState() {
    monitor.writeState();
    // Test that writeState() runs without exceptions
  }

}
