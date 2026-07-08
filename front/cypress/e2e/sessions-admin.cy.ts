let jwtToken = '';

beforeEach(() => {
  // cy.get('@jwtToken').then ((jwtToken) => {
    cy.intercept("/api/**", (req) => {
        req.url = req.url.replace('4200', '8080');
        req.headers.host = req.headers.host.replace('4200', '8080');
        // req.headers.Authorization = `Bearer: ${jwtToken}`;
        console.log(req.headers);
        // req.continue();
    });
  // })
})

function logUser(email: string, password: string): void {

  cy.visit("/login");

  cy.intercept("/api/auth/**", (req) => {
      req.url = req.url.replace('4200', '8080');
      req.headers.host = req.headers.host.replace('4200', '8080');
      // req.continue();
  }).as("login");
  cy.get('[data-testid="login-form__email"]').type(email);
  cy.get('[data-testid="login-form__password"]').type(password);
  cy.get('[data-testid="login-form__submit"]').click();

  cy.wait("@login");
}

function selectMaterialDropDown(formControlName: string, selectOption: string) {
  cy.get(`[formControlName="${formControlName}"]`).click().then(() => {
    cy.get(`mat-option`).should('contain', selectOption);
    cy.get(`mat-option:contains("${selectOption}")`).first().click().then(() => {
      // After click, mat-select should contain the text of the selected option
      cy.get(`[formcontrolname="${formControlName}"]`).contains(selectOption);
    });
  });
}


describe('Sessions as admin spec', () => {
  it('display a list of sessions for admin', () => {
    logUser("yoga@studio.com", "test!1234");

    cy.location().should((location) => {
      expect(location.pathname).to.eq('/sessions')
    });

    
    let sessionInfo = {
      name: '-Test Session CREATE-',
      description: 'Test Description Create',
      date: new Date,
      users: []
    }
    // création d'une session
    // le bouton de création est visible
    cy.get('[data-testid="session__create-button"]').should('be.visible').click();
    let sessionDate: string = sessionInfo.date.getFullYear().toString();
    sessionDate += '-';
    sessionDate += ('00' + (sessionInfo.date.getMonth() + 1)).slice(-2);
    sessionDate += '-';
    sessionDate += ('00' + (sessionInfo.date.getDate() + 1)).slice(-2);
    cy.get('[data-testid="session-form__name"]').type(sessionInfo.name)
    cy.get('[data-testid="session-form__date"]').type(sessionDate);
    cy.get('[data-testid="session-form__description"]').type(sessionInfo.description);
    selectMaterialDropDown('teacher_id', 'NO_SESSION GUY');
    cy.get('[data-testid="session-form__submit-button"]').click();
    cy.location().should((location) => {
      expect(location.pathname).to.eq('/sessions')
    });

    // vérification que la session est créée
    cy.get('.items').should('be.visible').children().its('length').should('be.greaterThan', 0);
    cy.contains(sessionInfo.name).should('be.visible');
    cy.contains(sessionInfo.description).should('be.visible');


    let sessionInfoUpdate = {
      name: '[Test Session UPDATE]',
      description: 'Test Description UPDATE',
      date: new Date,
      users: []
    }
    // modification de la session
    cy.get('[data-testid="session__item-list"]')
      .get(`.item:contains("${sessionInfo.name}") [data-testid="session-item__edit-button"]`)
      .should('be.visible').click();

    cy.get('[data-testid="session-form__name"]').clear().type(sessionInfoUpdate.name)
    cy.get('[data-testid="session-form__description"]').clear().type(sessionInfoUpdate.description);
    cy.get('[data-testid="session-form__submit-button"]').click();

    // vérification que la session est modifiée
    // cy.get('.items').should('be.visible').children().its('length').should('be.greaterThan', 0);
    cy.contains(sessionInfoUpdate.name).should('be.visible');
    cy.contains(sessionInfoUpdate.description).should('be.visible');
    cy.location().should((location) => {
      expect(location.pathname).to.eq('/sessions')
    });

    // suppression de la session
    cy.get('[data-testid="session__item-list"]')
      .get('.item:last-child [data-testid="session-item__detail-button"]')
      .should('be.visible').click();

    // le bouton delete est visible
    cy.get('[data-testid="session-detail__delete-button"]')
      .should('be.visible').click();

    // on est sur la page session
    cy.location().should((location) => {
      expect(location.pathname).to.eq('/sessions')
    });
    // la session n'est plus disponible
    cy.get(`.item:contains("${sessionInfoUpdate.name}")`).should('not.exist');


    //vérification de la page my account
    cy.get('[data-testid="nav__account-link"]')
      .should('be.visible').click();

    cy.get('[data-testid="me__delete-account-button"]').should('not.exist');
    cy.get('[data-testid="me__admin-info"]').should('be.visible');

    // logout
    cy.get('[data-testid="nav__logout-link"]')
      .should('be.visible').click();

    cy.location().should((location) => {
      expect(location.pathname).to.eq('/login')
    });
  });

});
