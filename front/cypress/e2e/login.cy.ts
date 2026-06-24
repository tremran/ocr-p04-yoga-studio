before(() => {
    cy.intercept("/api/**", (req) => {
        req.url = req.url.replace('4200', '8080');
        req.headers.host = req.headers.host.replace('4200', '8080');
        // req.continue();
    });
})

describe('Login spec', () => {
  it('Login successfull', () => {
    cy.visit('/login');

    cy.get('input[formControlName=email]').type("yoga@studio.com")
    cy.get('input[formControlName=password]').type("test!1234{enter}{enter}")

    cy.url().should('include', '/sessions')
  });

  it('display error message with wrong credentials', () => {
    cy.visit('/login')

    cy.get('input[formControlName=email]').type("wrong@email.com")
    cy.get('input[formControlName=password]').type("test!1234{enter}{enter}")

    cy.get(".error").should('be.visible')
  });

  it('display error message if all fields are not filled', () => {
    cy.visit('/login')

    cy.get('input[formControlName=email]').type("wrong@email.com{enter}{enter}");
    cy.get(".error").should('be.visible');

    cy.get('input[formControlName=email]').clear();
    cy.get('input[formControlName=password]').clear();

    cy.get('input[formControlName=password]').type("test!1234{enter}{enter}");
    cy.get(".error").should('be.visible');

  });
});