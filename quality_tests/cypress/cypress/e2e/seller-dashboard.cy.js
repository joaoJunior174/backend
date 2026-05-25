describe('Seller Dashboard API', () => {
  describe('Authentication', () => {
    it('returns 401 without token on protected route', () => {
      cy.request({
        method: 'GET',
        url: '/api/v1/orders',
        failOnStatusCode: false,
      }).then((res) => {
        expect(res.status).to.eq(401);
        expect(res.body.error).to.eq('AUTHENTICATION_ERROR');
      });
    });

    it('login returns JWT and sellerId', () => {
      cy.loginSeller('seller1', 'changeme').then((body) => {
        expect(body.accessToken).to.be.a('string').and.not.be.empty;
        expect(body.sellerId).to.eq(1001);
      });
    });

    it('invalid credentials return 401', () => {
      cy.request({
        method: 'POST',
        url: '/api/v1/auth/login',
        body: { username: 'seller1', password: 'wrong' },
        failOnStatusCode: false,
      }).then((res) => {
        expect(res.status).to.eq(401);
        expect(res.body.error).to.eq('AUTHENTICATION_ERROR');
      });
    });
  });

  describe('Orders', () => {
    beforeEach(() => cy.loginSeller());

    it('lists orders for authenticated seller', () => {
      cy.request({
        method: 'GET',
        url: '/api/v1/orders?page=0&size=10',
        headers: Cypress.authHeaders(),
      }).then((res) => {
        expect(res.status).to.eq(200);
        expect(res.body.content).to.be.an('array');
        expect(res.body.content.length).to.be.greaterThan(0);
        res.body.content.forEach((order) => {
          expect(order.sellerId).to.eq(1001);
        });
      });
    });

    it('gets order detail with items', () => {
      cy.request({
        method: 'GET',
        url: '/api/v1/orders/1',
        headers: Cypress.authHeaders(),
      }).then((res) => {
        expect(res.status).to.eq(200);
        expect(res.body.items).to.be.an('array').and.not.be.empty;
        expect(res.body.buyer.email).to.exist;
      });
    });

    it('seller2 cannot access seller1 order', () => {
      cy.loginSeller('seller2', 'changeme').then(() => {
        cy.request({
          method: 'GET',
          url: '/api/v1/orders/1',
          headers: Cypress.authHeaders(),
          failOnStatusCode: false,
        }).then((res) => {
          expect(res.status).to.eq(404);
        });
      });
    });
  });

  describe('Catalogs and Products', () => {
    beforeEach(() => cy.loginSeller());

    it('lists catalogs', () => {
      cy.request({
        method: 'GET',
        url: '/api/v1/catalogs',
        headers: Cypress.authHeaders(),
      }).then((res) => {
        expect(res.status).to.eq(200);
        expect(res.body.content.length).to.be.greaterThan(0);
      });
    });

    it('imports catalogs via csv', () => {
      const name = `CSV Catalog ${Date.now()}`;
      const csv = `name,status\n${name},ENABLED\n`;
      const blob = new Blob([csv], { type: 'text/csv' });
      const form = new FormData();
      form.append('file', blob, 'catalogs.csv');
      cy.window().then((win) =>
        win.fetch('/api/v1/catalogs/import', {
          method: 'POST',
          headers: { Authorization: `Bearer ${Cypress.env('authToken')}` },
          body: form,
        }),
      ).then((res) => {
        expect(res.status).to.eq(200);
        return res.json();
      }).then((body) => {
        expect(body.created + body.updated).to.be.greaterThan(0);
      });
    });

    it('imports products via csv', () => {
      const sku = `CSV-SKU-${Date.now()}`;
      const csv = `sku,name,price,status,description,catalog_ids\n${sku},Prod CSV,12.5,ENABLED,Teste,1\n`;
      const blob = new Blob([csv], { type: 'text/csv' });
      const form = new FormData();
      form.append('file', blob, 'products.csv');
      cy.window().then((win) =>
        win.fetch('/api/v1/products/import', {
          method: 'POST',
          headers: { Authorization: `Bearer ${Cypress.env('authToken')}` },
          body: form,
        }),
      ).then((res) => {
        expect(res.status).to.eq(200);
        return res.json();
      }).then((body) => {
        expect(body.created).to.be.greaterThan(0);
      });
    });

    it('creates catalog and product', () => {
      const catalogName = `Catalog Cypress ${Date.now()}`;
      cy.request({
        method: 'POST',
        url: '/api/v1/catalogs',
        headers: Cypress.authHeaders(),
        body: { name: catalogName, status: 'ENABLED' },
      }).then((catalogRes) => {
        expect(catalogRes.status).to.eq(201);
        const catalogId = catalogRes.body.id;
        const sku = `SKU-CY-${Date.now()}`;
        cy.request({
          method: 'POST',
          url: '/api/v1/products',
          headers: Cypress.authHeaders(),
          body: {
            sku,
            name: 'Produto Cypress',
            description: 'Teste E2E',
            price: 99.9,
            status: 'ENABLED',
          },
        }).then((productRes) => {
          expect(productRes.status).to.eq(201);
          const productId = productRes.body.id;
          expect(productRes.body.catalogIds).to.be.an('array').that.is.empty;
          cy.request({
            method: 'POST',
            url: `/api/v1/catalogs/${catalogId}/products`,
            headers: Cypress.authHeaders(),
            body: { productIds: [productId] },
          }).then((assignRes) => {
            expect(assignRes.status).to.eq(204);
            cy.request({
              method: 'GET',
              url: `/api/v1/products/${productId}`,
              headers: Cypress.authHeaders(),
            }).then((getRes) => {
              expect(getRes.body.catalogIds).to.include(catalogId);
            });
          });
        });
      });
    });
  });

  describe('Questions and Answers', () => {
    beforeEach(() => cy.loginSeller());

    it('lists open questions ordered by priority', () => {
      cy.request({
        method: 'GET',
        url: '/api/v1/questions/open?page=0&size=20',
        headers: Cypress.authHeaders(),
      }).then((res) => {
        expect(res.status).to.eq(200);
        const open = res.body.content.filter((q) => q.status === 'OPEN');
        expect(open.length).to.be.greaterThan(0);
        const priorities = open.map((q) => q.priority);
        const sorted = [...priorities].sort((a, b) => a - b);
        expect(priorities).to.deep.equal(sorted);
        const minPriority = Math.min(...priorities);
        const highestPriorityItems = open.filter((q) => q.priority === minPriority);
        expect(highestPriorityItems.length).to.be.greaterThan(0);
      });
    });

    it('creates question, answers without auto-resolve, then resolves by order', () => {
      cy.request({
        method: 'POST',
        url: '/api/v1/orders/1/questions',
        headers: Cypress.authHeaders(),
        body: {
          buyerId: 'cypress-buyer',
          text: 'Dúvida Cypress',
          problemType: 'OTHER',
        },
      }).then((createRes) => {
        expect(createRes.status).to.eq(201);
        expect(createRes.body.status).to.eq('OPEN');
        const questionId = createRes.body.id;
        cy.request({
          method: 'POST',
          url: `/api/v1/questions/${questionId}/buyer-messages`,
          headers: Cypress.authHeaders(),
          body: { text: 'Follow-up do comprador' },
        }).then((buyerRes) => {
          expect(buyerRes.status).to.eq(201);
          expect(buyerRes.body.text).to.eq('Follow-up do comprador');
        });
        cy.request({
          method: 'POST',
          url: `/api/v1/questions/${questionId}/answers`,
          headers: Cypress.authHeaders(),
          body: { text: 'Resposta Cypress' },
        }).then((answerRes) => {
          expect(answerRes.status).to.eq(201);
          expect(answerRes.body.text).to.eq('Resposta Cypress');
        });
        cy.request({
          method: 'GET',
          url: `/api/v1/orders/1/questions?status=OPEN`,
          headers: Cypress.authHeaders(),
        }).then((openRes) => {
          const stillOpen = openRes.body.content.find((q) => q.id === questionId);
          expect(stillOpen.status).to.eq('OPEN');
          expect(stillOpen.buyerMessages).to.have.length(1);
          expect(stillOpen.answers).to.have.length(1);
        });
        cy.request({
          method: 'POST',
          url: '/api/v1/orders/1/questions/resolve',
          headers: Cypress.authHeaders(),
        }).then((resolveRes) => {
          expect(resolveRes.status).to.eq(200);
          expect(resolveRes.body.resolvedCount).to.be.greaterThan(0);
        });
        cy.request({
          method: 'GET',
          url: `/api/v1/orders/1/questions?status=RESOLVED`,
          headers: Cypress.authHeaders(),
        }).then((listRes) => {
          const resolved = listRes.body.content.find((q) => q.id === questionId);
          expect(resolved.status).to.eq('RESOLVED');
          expect(resolved.resolvedAt).to.exist;
        });
      });
    });

    it('validation error on empty answer', () => {
      cy.request({
        method: 'POST',
        url: '/api/v1/questions/1/answers',
        headers: Cypress.authHeaders(),
        body: { text: '' },
        failOnStatusCode: false,
      }).then((res) => {
        expect(res.status).to.eq(400);
        expect(res.body.error).to.eq('VALIDATION_ERROR');
      });
    });
  });

  describe('API client token (scoped)', () => {
    let clientKey;
    let clientSecret;

    before(() => {
      cy.loginSeller();
      cy.request({
        method: 'POST',
        url: '/api/v1/security/clients',
        headers: Cypress.authHeaders(),
        body: { name: 'Cypress API Client', scopes: ['BUYER_MESSAGING'] },
      }).then((res) => {
        expect(res.status).to.eq(201);
        clientKey = res.body.clientKey;
        clientSecret = res.body.clientSecret;
      });
    });

    it('issues client token with key and secret', () => {
      cy.issueClientToken(clientKey, clientSecret).then((body) => {
        expect(body.accessToken).to.be.a('string').and.not.be.empty;
        expect(body.scopes).to.include('BUYER_MESSAGING');
      });
    });

    it('client token accesses only buyer messaging endpoints', () => {
      cy.loginSeller();
      cy.request({
        method: 'POST',
        url: '/api/v1/orders/3/questions',
        headers: Cypress.authHeaders(),
        body: {
          buyerId: 'cypress-api-client',
          text: 'Pergunta para token de cliente',
          problemType: 'OTHER',
        },
      }).then((createRes) => {
        expect(createRes.status).to.eq(201);
        const questionId = createRes.body.id;
        const orderId = createRes.body.orderId;

        cy.issueClientToken(clientKey, clientSecret).then((tokenBody) => {
          const headers = Cypress.clientAuthHeaders(tokenBody.accessToken);

          cy.request({
            method: 'GET',
            url: `/api/v1/orders/${orderId}/questions`,
            headers,
          }).then((res) => {
            expect(res.status).to.eq(200);
          });

          cy.request({
            method: 'POST',
            url: `/api/v1/questions/${questionId}/buyer-messages`,
            headers,
            body: { text: 'Cypress client message' },
          }).then((res) => {
            expect(res.status).to.eq(201);
          });

          cy.request({
            method: 'GET',
            url: '/api/v1/orders',
            headers,
            failOnStatusCode: false,
          }).then((res) => {
            expect(res.status).to.eq(403);
            expect(res.body.error).to.eq('ACCESS_DENIED');
          });

          cy.request({
            method: 'GET',
            url: '/api/v1/security/clients',
            headers,
            failOnStatusCode: false,
          }).then((res) => {
            expect(res.status).to.eq(403);
            expect(res.body.error).to.eq('ACCESS_DENIED');
          });

          cy.request({
            method: 'POST',
            url: `/api/v1/questions/${questionId}/answers`,
            headers,
            body: { text: 'blocked' },
            failOnStatusCode: false,
          }).then((res) => {
            expect(res.status).to.eq(403);
            expect(res.body.error).to.eq('ACCESS_DENIED');
          });
        });
      });
    });
  });
});
