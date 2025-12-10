/* generated using openapi-typescript-codegen -- do no edit */
/* istanbul ignore file */
/* tslint:disable */
/* eslint-disable */
import type { BaseResponse_long_ } from '../models/BaseResponse_long_';
import type { BaseResponse_Page_SolutionVO_ } from '../models/BaseResponse_Page_SolutionVO_';
import type { BaseResponse_SolutionVO_ } from '../models/BaseResponse_SolutionVO_';
import type { SolutionAddRequest } from '../models/SolutionAddRequest';
import type { SolutionQueryRequest } from '../models/SolutionQueryRequest';

import type { CancelablePromise } from '../core/CancelablePromise';
import { OpenAPI } from '../core/OpenAPI';
import { request as __request } from '../core/request';

export class SolutionControllerService {

    /**
     * addSolution
     * @param request request
     * @returns BaseResponse_long_ OK
     * @returns any Created
     * @throws ApiError
     */
    public static addSolutionUsingPost(
request: SolutionAddRequest,
): CancelablePromise<BaseResponse_long_ | any> {
        return __request(OpenAPI, {
            method: 'POST',
            url: '/api/community/solution/add',
            body: request,
            errors: {
                401: `Unauthorized`,
                403: `Forbidden`,
                404: `Not Found`,
            },
        });
    }

    /**
     * listSolutionByPage
     * @param queryRequest queryRequest
     * @returns BaseResponse_Page_SolutionVO_ OK
     * @returns any Created
     * @throws ApiError
     */
    public static listSolutionByPageUsingPost(
queryRequest: SolutionQueryRequest,
): CancelablePromise<BaseResponse_Page_SolutionVO_ | any> {
        return __request(OpenAPI, {
            method: 'POST',
            url: '/api/community/solution/list',
            body: queryRequest,
            errors: {
                401: `Unauthorized`,
                403: `Forbidden`,
                404: `Not Found`,
            },
        });
    }

    /**
     * getSolutionById
     * @param id id
     * @returns BaseResponse_SolutionVO_ OK
     * @throws ApiError
     */
    public static getSolutionByIdUsingGet(
id: number,
): CancelablePromise<BaseResponse_SolutionVO_> {
        return __request(OpenAPI, {
            method: 'GET',
            url: '/api/community/solution/{id}',
            path: {
                'id': id,
            },
            errors: {
                401: `Unauthorized`,
                403: `Forbidden`,
                404: `Not Found`,
            },
        });
    }

}
