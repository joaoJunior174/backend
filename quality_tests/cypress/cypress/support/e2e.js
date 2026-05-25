Cypress.Commands.add('loginSeller', (username = 'seller1', password = 'changeme') => {
  return cy.request({
    method: 'POST',
    url: '/api/v1/auth/login',
    body: { username, password },
  }).then((response) => {
    expect(response.status).to.eq(200);
    Cypress.env('authToken', response.body.accessToken);
    Cypress.env('sellerId', response.body.sellerId);
    return response.body;
  });
});

/** Objeto plain — não usar cy.command dentro de cy.request({ headers }) */
function authHeaders() {
  return {
    Authorization: `Bearer ${Cypress.env('authToken')}`,
    'Content-Type': 'application/json',
  };
}

Cypress.authHeaders = authHeaders;

Cypress.Commands.add('issueClientToken', (clientKey, clientSecret) => {
  return cy
    .request({
      method: 'POST',
      url: '/api/v1/auth/token',
      body: { clientKey, clientSecret },
    })
    .then((res) => {
      expect(res.status).to.eq(200);
      return res.body;
    });
});

function clientAuthHeaders(accessToken) {
  return {
    Authorization: `Bearer ${accessToken}`,
    'Content-Type': 'application/json',
  };
}

Cypress.clientAuthHeaders = clientAuthHeaders;
