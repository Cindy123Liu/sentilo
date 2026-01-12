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
package org.sentilo.web.catalog.test.filter;

import org.junit.Ignore;
import org.junit.Test;

/**
 * Test class for URL rewrite rules.
 * 
 * DISABLED: The tuckey urlrewritefilter library (version 4.0.3) uses javax.servlet
 * and is not compatible with Jakarta EE 9+ (jakarta.servlet). This test class has been
 * disabled until a Jakarta-compatible version of the library is available.
 */
@Ignore("Disabled: tuckey urlrewritefilter library uses javax.servlet and is not compatible with Jakarta EE 9+")
public class URLRewriteRulesTest {

  @Test
  public void placeholderTest() {
    // Placeholder test to prevent empty test class warnings
  }

}
