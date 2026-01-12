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
package org.sentilo.agent.relational.test.listener;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.sentilo.agent.common.metrics.AgentMetricsCounter;
import org.sentilo.agent.relational.listener.MessageListenerImpl;
import org.sentilo.agent.relational.service.RelationalService;
import org.sentilo.common.domain.EventMessage;
import org.sentilo.common.enums.SubscribeType;
import org.sentilo.common.test.AbstractBaseTest;
import org.sentilo.common.utils.DateUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.Message;
import org.springframework.test.util.ReflectionTestUtils;

public class MessageListenerImplTest extends AbstractBaseTest {

  final String dsName = "provider1Ds";
  @Mock
  private RelationalService service;
  @Mock
  private Message message;
  @Mock
  private AgentMetricsCounter metricsCounters;

  private MessageListenerImpl listener;

  @Before
  public void setUp() {
    MockitoAnnotations.openMocks(this);
    listener = new MessageListenerImpl("test-listener");
    ReflectionTestUtils.setField(listener, "service", service);
    ReflectionTestUtils.setField(listener, "metricsCounters", metricsCounters);
  }

  @Test
  public void doWithMessage() {
    final EventMessage eventMessage = buildDataEventMessage();

    listener.doWithMessage(eventMessage);

    verify(service).process(eventMessage);
    assertEquals("sensor1", eventMessage.getSensor());
    assertEquals("provider1", eventMessage.getProvider());
    assertEquals("43", eventMessage.getMessage());

  }

  @Test
  public void validateEventMessage() {
    final EventMessage eventMessage = buildFakeAlarmEventMessage();

    listener.doWithMessage(eventMessage);

    verify(service, times(0)).process(eventMessage);
    // Test that invalid event message is not processed
  }

  @Test
  public void dataAccessException() {
    final EventMessage eventMessage = buildAlarmEventMessage();

    doThrow(new DataAccessException("mockMsg") {

      /**
       *
       */
      private static final long serialVersionUID = 1L;
    }).when(service).process(eventMessage);

    listener.doWithMessage(eventMessage);

    verify(service).process(eventMessage);
    // Test that DataAccessException is handled gracefully
  }

  private EventMessage buildDataEventMessage() {
    final EventMessage event = new EventMessage();
    event.setProvider("provider1");
    event.setSensor("sensor1");
    event.setMessage("43");
    event.setTimestamp("09/09/2013T15:55:17");
    event.setType(SubscribeType.DATA.name());
    event.setTopic("/data/provider1/sensor1");
    event.setTime(DateUtils.parseTimestamp(event.getTimestamp()));
    event.setPublishedAt(System.currentTimeMillis());

    return event;
  }

  private EventMessage buildAlarmEventMessage() {
    final EventMessage event = new EventMessage();
    event.setAlert("alarm1");
    event.setMessage("test alarm message");
    event.setTimestamp("09/09/2013T15:55:17");
    event.setPublisher("app demo");
    event.setType(SubscribeType.ALARM.name());
    event.setTopic("/alarm/alarm1");
    event.setTime(DateUtils.parseTimestamp(event.getTimestamp()));
    event.setPublishedAt(System.currentTimeMillis());

    return event;
  }

  private EventMessage buildFakeAlarmEventMessage() {
    final EventMessage event = new EventMessage();
    event.setAlert("alarm1");
    event.setTimestamp("09/09/2013T15:55:17");
    event.setPublisher("app demo");
    event.setType(SubscribeType.ALARM.name());
    event.setTopic("/alarm/alarm1");
    event.setTime(DateUtils.parseTimestamp(event.getTimestamp()));
    event.setPublishedAt(System.currentTimeMillis());

    return event;
  }
}
