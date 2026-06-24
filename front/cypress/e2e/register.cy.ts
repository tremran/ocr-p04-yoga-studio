before(() => {
  cy.intercept("/api/**", (req) => {
      req.url = req.url.replace('4200', '8080');
      req.headers.host = req.headers.host.replace('4200', '8080');
      // req.continue();
  });
});

describe('Register spec', () => {
  it('registers successfully', () => {
    cy.visit('/register');

    // we don't want to create a user at every test
    cy.intercept('POST', '/api/auth/register', {
      message: "User registered successfully!",
    });

    cy.get('input[formControlName=firstName]').type("John");
    cy.get('input[formControlName=lastName]').type("Doe");

    cy.get('input[formControlName=email]').type("john@doe.com");
    cy.get('input[formControlName=password]').type(`${"test!1234"}{enter}{enter}`);

    cy.url().should('include', '/login');
  });

  it('should display an error if some data are missing', () => {
    cy.visit('/register')

    cy.get('input[formControlName=firstName]').type(" ");
    cy.get('input[formControlName=lastName]').type("Doe");

    cy.get('input[formControlName=email]').type("john@doe.com");
    cy.get('input[formControlName=password]').type(`${"test!1234"}{enter}{enter}`);

    cy.get(".error").should('be.visible');
  })
});