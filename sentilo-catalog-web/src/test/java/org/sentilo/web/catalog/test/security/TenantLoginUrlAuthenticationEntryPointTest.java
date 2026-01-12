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
package org.sentilo.web.catalog.test.security;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.sentilo.web.catalog.context.TenantContextHolder;
import org.sentilo.web.catalog.security.TenantLoginUrlAuthenticationEntryPoint;
import org.sentilo.web.catalog.utils.TenantUtils;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.RedirectStrategy;

public class TenantLoginUrlAuthenticationEntryPointTest {

  @Mock
  private HttpServletRequest request;

  @Mock
  private HttpServletResponse response;

  @Mock
  private AuthenticationException exception;

  @Mock
  private RedirectStrategy redirectStrategy;

  @Before
  public void setUp() {
    MockitoAnnotations.openMocks(this);
    when(request.getServerPort()).thenReturn(8080);
    when(request.getScheme()).thenReturn("http");
    when(request.getServerName()).thenReturn("catalog.sentilo.io");
  }

  @Test
  public void determineUrlToUseForThisRequest() throws Exception {
    final String redirectUrl = "http://catalog.sentilo.io:8080/auth/login";
    when(response.encodeRedirectURL(redirectUrl)).thenReturn(redirectUrl);
    final TenantLoginUrlAuthenticationEntryPoint entryPoint = new TenantLoginUrlAuthenticationEntryPoint();

    entryPoint.commence(request, response, exception);

    verify(response).sendRedirect(redirectUrl);
  }

  @Test
  public void multitenantDetermineUrlToUseForThisRequest() throws Exception {
    final TenantLoginUrlAuthenticationEntryPoint entryPoint = new TenantLoginUrlAuthenticationEntryPoint();
    final String redirectUrl = "http://catalog.sentilo.io:8080/mockTenant/auth/login";

    try (MockedStatic<TenantContextHolder> mockedTenantContextHolder = Mockito.mockStatic(TenantContextHolder.class);
         MockedStatic<TenantUtils> mockedTenantUtils = Mockito.mockStatic(TenantUtils.class)) {

      when(response.encodeRedirectURL(redirectUrl)).thenReturn(redirectUrl);
      mockedTenantContextHolder.when(TenantContextHolder::hasContext).thenReturn(true);
      mockedTenantUtils.when(TenantUtils::getCurrentTenant).thenReturn("mockTenant");

      entryPoint.commence(request, response, exception);

      verify(response).sendRedirect(redirectUrl);
    }
  }

}
