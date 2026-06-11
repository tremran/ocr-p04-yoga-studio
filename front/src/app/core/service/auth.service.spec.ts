import { TestBed } from '@angular/core/testing';
import {AuthService} from './auth.service';
import { RegisterRequest } from '../models/registerRequest.interface';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting, RequestMatch } from '@angular/common/http/testing';
import { LoginRequest } from '../models/loginRequest.interface';

describe('AuthService', () => {
    let authService: AuthService;
    let httpCtrl: HttpTestingController;
    beforeEach(() => {
        TestBed.configureTestingModule({
            providers: [
                AuthService,
                provideHttpClient(),
                provideHttpClientTesting()
            ]
        });
        authService = TestBed.inject(AuthService);
        httpCtrl = TestBed.inject(HttpTestingController);
    });

    describe('register', () => {
        const registerRequest: RegisterRequest = {
            email: "test@test.fr",
            firstName: "John",
            lastName: "Doe",
            password: "test",
        }
        it('should call the api', () => {
            authService.register(registerRequest).subscribe();
            const expectedRequest: RequestMatch = { method: "POST", url: "/api/auth/register" };
            httpCtrl.expectOne(expectedRequest);
        });
    });

    describe('login', () => {
        const loginRequest: LoginRequest = {
            email: "test@test.fr",
            password: "test"
        }

        it('should call the api', () => {
            authService.login(loginRequest).subscribe();
            const expectedRequest: RequestMatch = { method: "POST", url: "/api/auth/login" };

            httpCtrl.expectOne(expectedRequest);
        });
    })
});